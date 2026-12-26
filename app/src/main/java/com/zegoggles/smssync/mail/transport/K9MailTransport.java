/*
 * Copyright (c) 2010 Jan Berkel <jan.berkel@gmail.com>
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.zegoggles.smssync.mail.transport;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Uri;
import androidx.annotation.NonNull;
import android.text.TextUtils;
import android.util.Log;
import com.fsck.k9.mail.AuthenticationFailedException;
import com.fsck.k9.mail.FetchProfile;
import com.fsck.k9.mail.Folder;
import com.fsck.k9.mail.Folder.FolderType;
import com.fsck.k9.mail.Message;
import com.fsck.k9.mail.MessagingException;
import com.fsck.k9.mail.internet.BinaryTempFileBody;
import com.fsck.k9.mail.ssl.DefaultTrustedSocketFactory;
import com.fsck.k9.mail.ssl.TrustedSocketFactory;
import com.fsck.k9.mail.store.imap.ImapFolder;
import com.fsck.k9.mail.store.imap.ImapMessage;
import com.fsck.k9.mail.store.imap.ImapResponse;
import com.fsck.k9.mail.store.imap.ImapSearcher;
import com.fsck.k9.mail.store.imap.ImapStore;
import com.fsck.k9.mail.store.imap.NegativeImapResponseException;
import com.fsck.k9.mail.store.imap.XOAuth2AuthenticationFailedException;
import com.zegoggles.smssync.mail.BackupStoreConfig;
import com.zegoggles.smssync.mail.ConversionResult;
import com.zegoggles.smssync.mail.DataType;
import com.zegoggles.smssync.mail.Headers;
import com.zegoggles.smssync.mail.MessageConverter;
import com.zegoggles.smssync.mail.PinnedCertificateSocketFactory;
import com.zegoggles.smssync.mail.TlsTrustPolicy;
import com.zegoggles.smssync.preferences.DataTypePreferences;
import com.zegoggles.smssync.service.exception.RequiresLoginException;

import android.content.ContentValues;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static android.content.Context.CONNECTIVITY_SERVICE;
import static com.zegoggles.smssync.App.LOCAL_LOGV;
import static com.zegoggles.smssync.App.TAG;
import static java.util.Collections.sort;
import static java.util.Locale.ENGLISH;

/**
 * The sole k-9 adapter implementing {@link MailTransport}.
 *
 * <p>This is the ONLY class permitted to import {@code com.fsck.k9.mail.*} transport types.
 * All IMAP protocol logic is copied verbatim from the original {@code BackupImapStore}
 * (a reshape, not a rewrite). Uses composition: holds a private {@link BackupImapStoreDelegate}
 * (an {@code ImapStore} subclass) to avoid the checked-exception conflict between
 * {@code Store.checkSettings() throws MessagingException} and
 * {@code MailTransport.checkSettings() throws MailException}.
 *
 * <p>Constructor maps {@link MailTransportConfig#tlsPolicy} to the appropriate
 * {@link TrustedSocketFactory} per CNTR-MODERNIZATION-001:
 * {@code SYSTEM_VALIDATED} → {@code DefaultTrustedSocketFactory};
 * {@code PINNED_CERTIFICATE} → {@code PinnedCertificateSocketFactory}.
 *
 * <p>Per CNTR-MODERNIZATION-007 §K-9 adapter and DES-MODERNIZATION-009 §k-9 adapter.
 */
public class K9MailTransport implements MailTransport {

    private final BackupImapStoreDelegate store;
    private final TrustedSocketFactory resolvedSocketFactory;

    /**
     * Package-private constructor for testing: accepts a pre-built delegate and factory.
     * Skips the context-based factory resolution and BinaryTempFileBody initialization.
     */
    /* package, for testing */
    K9MailTransport(BackupImapStoreDelegate delegate, TrustedSocketFactory factory) {
        this.store = delegate;
        this.resolvedSocketFactory = factory;
    }

    /**
     * Constructs a {@code K9MailTransport} from an app-owned config.
     *
     * <p>Maps {@link MailTransportConfig#tlsPolicy} to a concrete {@link TrustedSocketFactory}:
     * <ul>
     *   <li>{@code SYSTEM_VALIDATED} → {@code new DefaultTrustedSocketFactory(context)}</li>
     *   <li>{@code PINNED_CERTIFICATE} → {@code new PinnedCertificateSocketFactory(context, host, pinnedCert)}</li>
     * </ul>
     *
     * <p>Moves the {@code BinaryTempFileBody.setTempDirectory()} call behind the adapter per
     * CNTR-MODERNIZATION-007 §Notes (MIME residual relocation; import removed from
     * {@code SmsRestoreService} in U-026).
     *
     * @param context Android context
     * @param config  app-owned configuration; {@code config.pinnedCert} must be non-null
     *                when {@code config.tlsPolicy == PINNED_CERTIFICATE}
     * @throws MailException if {@code tlsPolicy == PINNED_CERTIFICATE} but {@code pinnedCert} is null,
     *                       or if the k-9 ImapStore rejects the URI (cause preserved via getCause())
     */
    public K9MailTransport(Context context, MailTransportConfig config)
            throws MailException {
        this.resolvedSocketFactory = buildSocketFactory(context, config);
        try {
            this.store = new BackupImapStoreDelegate(context, config.storeUri,
                    this.resolvedSocketFactory);
        } catch (com.fsck.k9.mail.MessagingException e) {
            throw new MailException(e);
        }
        // Relocate BinaryTempFileBody temp-directory config behind the adapter
        // (CNTR-MODERNIZATION-007 §Notes — MIME residual). The import in
        // SmsRestoreService.java is removed in U-026 when the service is rewired.
        BinaryTempFileBody.setTempDirectory(context.getCacheDir());
    }

    /**
     * Resolves the appropriate {@link TrustedSocketFactory} for the given config.
     */
    private static TrustedSocketFactory buildSocketFactory(Context context,
                                                            MailTransportConfig config)
            throws MailException {
        if (config.tlsPolicy == TlsTrustPolicy.PINNED_CERTIFICATE) {
            if (config.pinnedCert == null) {
                throw new MailException(
                        "PINNED_CERTIFICATE policy requires a non-null pinnedCert");
            }
            Uri parsed = Uri.parse(config.storeUri);
            String host = parsed.getHost() != null ? parsed.getHost() : "";
            return new PinnedCertificateSocketFactory(context, host, config.pinnedCert);
        }
        // SYSTEM_VALIDATED (default)
        return new DefaultTrustedSocketFactory(context);
    }

    // -------------------------------------------------------------------------
    // MailTransport port implementation
    // -------------------------------------------------------------------------

    @Override
    public void checkSettings() throws MailException, RequiresLoginException {
        try {
            store.checkSettings();
        } catch (XOAuth2AuthenticationFailedException e) {
            throw new XOAuth2FailedException(e.getStatus(), e);
        } catch (AuthenticationFailedException e) {
            throw new RequiresLoginException();
        } catch (MessagingException e) {
            if ("Unable to get IMAP prefix".equals(e.getMessage())) {
                throw new TemporaryImapException(e);
            }
            throw new MailException(e);
        }
    }

    @Override
    public BackupFolderHandle openFolder(DataType type, DataTypePreferences prefs)
            throws MailException, RequiresLoginException {
        try {
            return new BackupFolderHandle(store.openFolder(type, prefs));
        } catch (XOAuth2AuthenticationFailedException e) {
            throw new XOAuth2FailedException(e.getStatus(), e);
        } catch (AuthenticationFailedException e) {
            throw new RequiresLoginException();
        } catch (MessagingException e) {
            if ("Unable to get IMAP prefix".equals(e.getMessage())) {
                throw new TemporaryImapException(e);
            }
            throw new MailException(e);
        }
    }

    /**
     * Appends messages to the IMAP folder and returns the confirmed max-date.
     *
     * <p>BUG-010 fix: returns {@code result.getMaxDate()} after a successful append so callers
     * can gate the watermark advance on the CONFIRMED return value rather than reading
     * {@code result.getMaxDate()} independently. The confirmation is the server's final OK to each
     * message; on any other final reply the k-9 layer throws (BUG-051), and so does this method:
     * a {@link MessageRefusedException} with the server's free text, filtered (U-088). No other
     * failure has that type, a refused search for the new message's id included.
     * The rule, the date's unit (MMS: seconds) and the limits: CNTR-MODERNIZATION-007, Rule 6.
     */
    @Override
    public long appendMessages(BackupFolderHandle folder, ConversionResult result)
            throws MailException, RequiresLoginException {
        try {
            List<Message> messages = result.getMessages();
            folder.folder.appendMessages(messages);
            // Return the confirmed max date. This value comes from the message DATE headers
            // set during conversion — never from wall-clock time. The caller writes the watermark
            // from this return value only, not from a separately-computed date. For MMS and call log
            // the watermark becomes this date; for SMS this date is the lower bound of the new
            // watermark, which never moves down.
            return result.getMaxDate();
        } catch (XOAuth2AuthenticationFailedException e) {
            throw new XOAuth2FailedException(e.getStatus(), e);
        } catch (AuthenticationFailedException e) {
            throw new RequiresLoginException();
        } catch (NegativeImapResponseException.RefusedAppend e) {
            // U-088: the one place of the adapter that says "the server has refused this message".
            throw new MessageRefusedException(
                    MessageRefusedException.textToShow(e.getResponseText(), store.userName()), e);
        } catch (MessagingException e) {
            if ("Unable to get IMAP prefix".equals(e.getMessage())) {
                throw new TemporaryImapException(e);
            }
            throw new MailException(e);
        }
    }

    @Override
    public List<MailMessageHandle> getMessages(BackupFolderHandle folder,
                                               int max,
                                               boolean flagged,
                                               Date since) throws MailException, RequiresLoginException {
        try {
            BackupImapStoreDelegate.BackupFolder backupFolder =
                    (BackupImapStoreDelegate.BackupFolder) folder.folder;
            List<ImapMessage> imapMessages = backupFolder.getMessagesInternal(max, flagged, since);
            List<MailMessageHandle> handles = new ArrayList<MailMessageHandle>(imapMessages.size());
            for (ImapMessage msg : imapMessages) {
                handles.add(new MailMessageHandle(msg.getUid(), msg));
            }
            return handles;
        } catch (XOAuth2AuthenticationFailedException e) {
            throw new XOAuth2FailedException(e.getStatus(), e);
        } catch (AuthenticationFailedException e) {
            throw new RequiresLoginException();
        } catch (MessagingException e) {
            if ("Unable to get IMAP prefix".equals(e.getMessage())) {
                throw new TemporaryImapException(e);
            }
            throw new MailException(e);
        }
    }

    @Override
    public void fetch(BackupFolderHandle folder,
                      List<MailMessageHandle> handles,
                      FetchSpec profile) throws MailException, RequiresLoginException {
        try {
            List<ImapMessage> messages = new ArrayList<ImapMessage>(handles.size());
            for (MailMessageHandle handle : handles) {
                messages.add(handle.message);
            }
            FetchProfile fp = new FetchProfile();
            if (profile == FetchSpec.BODY) {
                fp.add(FetchProfile.Item.BODY);
            } else {
                fp.add(FetchProfile.Item.DATE);
            }
            folder.folder.fetch(messages, fp, null);
        } catch (XOAuth2AuthenticationFailedException e) {
            throw new XOAuth2FailedException(e.getStatus(), e);
        } catch (AuthenticationFailedException e) {
            throw new RequiresLoginException();
        } catch (MessagingException e) {
            if ("Unable to get IMAP prefix".equals(e.getMessage())) {
                throw new TemporaryImapException(e);
            }
            throw new MailException(e);
        }
    }

    @Override
    public void closeFolders() {
        store.closeFolders();
    }

    /**
     * BUG-049: closes every connection of the k-9 store, pooled or in use, from any thread, and lets it open
     * none afterwards. The rule: CNTR-MODERNIZATION-007, Rule 7.
     */
    @Override
    public void close() {
        store.abortConnections();
    }

    /**
     * U-026: Bounded-residual converter bridge (CNTR-MODERNIZATION-007 §Converter residual).
     *
     * <p>Fetches the full message body for the given handle (via k-9 {@code folder.fetch})
     * then delegates to {@link MessageConverter} — which requires a k-9 {@code Message} — to
     * produce the {@link MessageImportResult}. Because {@code MailMessageHandle.message} is
     * package-private to {@code mail.transport}, this method is the only place in the codebase
     * where the k-9 message is unwrapped from the handle; the engine ({@code service.*}) never
     * sees the k-9 type.
     *
     * <p>Catches all conversion failures (MessagingException, IOException, IllegalArgumentException)
     * and returns {@link MessageImportResult#failure} so the engine can log and continue.
     */
    @Override
    public MessageImportResult importMessageBody(BackupFolderHandle folder,
                                                  MailMessageHandle handle,
                                                  MessageConverter converter) {
        final String uid = handle.uid;
        try {
            // Fetch the full body via k-9 (mirrors RestoreTask.java:240-245 pre-U-026)
            FetchProfile fp = new FetchProfile();
            fp.add(FetchProfile.Item.BODY);
            List<ImapMessage> fetchList = Collections.singletonList(handle.message);
            folder.folder.fetch(fetchList, fp, null);

            // Delegate to the bounded-residual converter (k-9 Message stays inside mail.transport)
            DataType dataType = converter.getDataType(handle.message);
            ContentValues contentValues = converter.messageToContentValues(handle.message);
            return new MessageImportResult(uid, dataType, contentValues);
        } catch (MessagingException e) {
            Log.e(TAG, "importMessageBody: MessagingException for uid=" + uid, e);
            return MessageImportResult.failure(uid);
        } catch (IOException e) {
            Log.e(TAG, "importMessageBody: IOException for uid=" + uid, e);
            return MessageImportResult.failure(uid);
        } catch (IllegalArgumentException e) {
            Log.e(TAG, "importMessageBody: IllegalArgumentException for uid=" + uid, e);
            return MessageImportResult.failure(uid);
        }
    }

    // -------------------------------------------------------------------------
    // Static validators — preserved from BackupImapStore (BackupImapStore.java:210-227)
    // -------------------------------------------------------------------------

    public static boolean isValidImapFolder(String imapFolder) {
        return !(imapFolder == null || imapFolder.length() == 0) &&
               !(imapFolder.charAt(0) == '/' || imapFolder.charAt(0) == ' ' ||
                 imapFolder.charAt(imapFolder.length() - 1) == ' ');
    }

    public static boolean isValidUri(String uri) {
        if (TextUtils.isEmpty(uri)) return false;
        Uri parsed = Uri.parse(uri);
        return parsed != null &&
            !TextUtils.isEmpty(parsed.getAuthority()) &&
            !TextUtils.isEmpty(parsed.getHost()) &&
            !TextUtils.isEmpty(parsed.getScheme()) &&
            (
            "imap".equalsIgnoreCase(parsed.getScheme()) ||
            "imap+ssl+".equalsIgnoreCase(parsed.getScheme()) ||
            "imap+tls+".equalsIgnoreCase(parsed.getScheme())
            );
    }

    // -------------------------------------------------------------------------
    // Delegate accessors (testing and logging)
    // -------------------------------------------------------------------------

    /** Package-private: returns the resolved {@link TrustedSocketFactory} for test assertions. */
    /* package, for testing */ TrustedSocketFactory getTrustedSocketFactory() {
        return resolvedSocketFactory;
    }

    /** Package-private: returns the delegate store for test assertions. */
    /* package, for testing */ BackupImapStoreDelegate getStoreDelegate() {
        return store;
    }

    public String getStoreUri() {
        return store.getStoreUri();
    }

    public String getStoreUriForLogging() {
        return store.getStoreUriForLogging();
    }

    @Override
    public String toString() {
        return "K9MailTransport{uri=" + getStoreUriForLogging() + "}";
    }

    // -------------------------------------------------------------------------
    // Package-private translation helper (test seam)
    // -------------------------------------------------------------------------

    /**
     * Package-private translation helper: translates a k-9 {@link MessagingException}
     * (or subtype) to the appropriate app-owned exception.
     *
     * <p>This seam is used by {@link K9MailTransportTranslationTest} to verify each row
     * of the exception-translation table independently, without requiring a live IMAP
     * connection. The catch ordering mirrors the adapter methods exactly:
     * XOAuth2 first (subtype of AuthenticationFailed), then AuthenticationFailed,
     * then magic-string check, then generic backstop. A refused APPEND is not translated here
     * but in {@link #appendMessages}, the only operation that can meet one (U-088).
     *
     * @param e the k-9 MessagingException to translate
     * @return the translated app-owned exception
     */
    /* package, for testing */
    static Exception translateMessagingException(MessagingException e) {
        if (e instanceof XOAuth2AuthenticationFailedException) {
            return new XOAuth2FailedException(((XOAuth2AuthenticationFailedException) e).getStatus(), e);
        }
        if (e instanceof AuthenticationFailedException) {
            return new RequiresLoginException();
        }
        if ("Unable to get IMAP prefix".equals(e.getMessage())) {
            return new TemporaryImapException(e);
        }
        return new MailException(e);
    }

    // =========================================================================
    // BackupImapStoreDelegate — inner k-9 ImapStore subclass
    // Verbatim from BackupImapStore.java; replaces inheritance with composition.
    // =========================================================================

    /**
     * Private k-9 ImapStore subclass containing all IMAP protocol logic verbatim from
     * {@code BackupImapStore}. Exists as an inner class so {@link K9MailTransport} can hold
     * it via composition (avoiding the {@code checkSettings()} checked-exception conflict
     * between {@code Store} and {@link MailTransport}).
     *
     * <p>All IMAP logic is preserved byte-for-byte. No protocol changes.
     */
    static class BackupImapStoreDelegate extends ImapStore {
        private final Map<DataType, BackupFolder> openFolders =
                new HashMap<DataType, BackupFolder>();

        BackupImapStoreDelegate(Context context, String uri, TrustedSocketFactory socketFactory)
                throws MessagingException {
            super(new BackupStoreConfig(uri),
                  socketFactory,
                  (ConnectivityManager) context.getSystemService(CONNECTIVITY_SERVICE));
        }

        /**
         * Opens (or returns a cached) BackupFolder for the given data type.
         * Verbatim from {@code BackupImapStore.getFolder()}.
         */
        BackupFolder openFolder(DataType type, DataTypePreferences preferences)
                throws MessagingException {
            BackupFolder folder = openFolders.get(type);
            if (folder == null) {
                String label = preferences.getFolder(type);
                if (label == null) throw new IllegalStateException("label is null");
                folder = createAndOpenFolder(type, label);
                openFolders.put(type, folder);
            }
            return folder;
        }

        /**
         * Closes all open folders, swallowing exceptions.
         * Verbatim from {@code BackupImapStore.closeFolders()} (BackupImapStore.java:77-87).
         */
        void closeFolders() {
            Collection<BackupFolder> folders = openFolders.values();
            for (BackupFolder folder : folders) {
                try {
                    folder.close();
                } catch (Exception e) {
                    Log.w(TAG, e);
                }
            }
            openFolders.clear();
        }

        /**
         * Credential-masking URI for logging.
         * Verbatim from {@code BackupImapStore.getStoreUriForLogging()} (BackupImapStore.java:98-114).
         */
        String getStoreUriForLogging() {
            Uri uri = Uri.parse(mStoreConfig.getStoreUri());
            String userInfo = uri.getUserInfo();
            if (!TextUtils.isEmpty(userInfo) && userInfo.contains(":")) {
                String[] parts = userInfo.split(":", 2);
                //noinspection ReplaceAllDot
                userInfo = parts[0] + ":" + (parts[1].replaceAll(".", "X"));
                String host = uri.getHost();
                if (uri.getPort() != -1) {
                    host += ":" + uri.getPort();
                }
                return uri.buildUpon().encodedAuthority(userInfo + "@" + host).toString();
            } else {
                return uri.toString();
            }
        }

        /**
         * U-088: the account's user name, for the filter of a refusal's text. Decoded from the store's URI as the
         * constructor has decoded it, which is why it cannot fail here.
         */
        String userName() {
            return decodeUri(mStoreConfig.getStoreUri()).username;
        }

        /** Package-private test seam: returns the resolved TrustedSocketFactory. */
        TrustedSocketFactory getTrustedSocketFactory() {
            return mTrustedSocketFactory;
        }

        String getStoreUri() {
            return mStoreConfig.getStoreUri();
        }

        // -------------------------------------------------------------------------
        // Constants for create→open retry (Gmail label propagation gap — BUG-011/BUG-013)
        // Package-private for test access.
        // -------------------------------------------------------------------------

        /**
         * Maximum number of open-after-CREATE attempts (BUG-013).
         *
         * <p>Set to 6 for remediation 3 (reconnect-and-retry). Each failed attempt drains the
         * IMAP connection pool so the next {@code open()} obtains a brand-new connection
         * (fresh login), which Gmail requires to see a newly-created label.
         *
         * <p>Backoff schedule (delays between attempts):
         * <ul>
         *   <li>Attempt 1→2: 1 s</li>
         *   <li>Attempt 2→3: 2 s</li>
         *   <li>Attempt 3→4: 4 s</li>
         *   <li>Attempt 4→5: 8 s (cap)</li>
         *   <li>Attempt 5→6: 8 s (cap)</li>
         * </ul>
         * Total inter-attempt delay budget: 1+2+4+8+8 = 23 s; worst-case wall-clock ~25-30 s
         * including IMAP round-trips.
         */
        /* package */ static final int MAX_CREATE_OPEN_RETRIES = 6;

        /**
         * Factory method that creates a {@link BackupFolder} for the given data type and label.
         * Package-private to allow test subclasses to inject mock folders (BUG-011 test seam).
         */
        /* package, for testing */ @NonNull BackupFolder createBackupFolder(DataType type,
                                                                              String label) {
            return new BackupFolder(this, label, type);
        }

        /**
         * Returns the delay in milliseconds to wait before the next open-after-create attempt.
         *
         * <p>Uses exponential backoff: {@code min(1000 × 2^(attempt-1), 8000)} ms.
         * For {@code attempt=1}: 1000 ms; {@code attempt=2}: 2000 ms; {@code attempt=3}: 4000 ms;
         * {@code attempt=4} and beyond: 8000 ms (cap). Across 6 attempts the total inter-attempt
         * delay budget is 1+2+4+8+8 = 23 s (BUG-013 remediation 3).
         *
         * <p>Package-private to allow test subclasses to zero the delay for fast unit tests.
         *
         * @param attempt the 1-based attempt number that just failed (delay before the NEXT attempt)
         * @return delay in milliseconds; always &gt; 0 in production
         */
        /* package, for testing */ long getRetryDelayMs(int attempt) {
            // Exponential: 1000 * 2^(attempt-1), capped at 8000 ms.
            long base = 1000L;
            long cap = 8000L;
            long delay = base << (attempt - 1); // 1000 * 2^(attempt-1)
            return Math.min(delay, cap);
        }

        /**
         * Closes the given folder (releasing its connection back to the pool) then drains the
         * pool so the next {@link ImapFolder#open} call is forced to create a brand-new
         * connection (fresh login).
         *
         * <p>Gmail does not expose a newly-created label on an existing session; only a fresh
         * login sees it. Calling this between retries in {@link #openWithRetryAfterCreate} is
         * therefore necessary to unblock the create→open sequence without waiting for a full
         * WorkManager retry (BUG-013 remediation 3).
         *
         * <p>Protected to allow test subclasses to override or spy on this seam.
         *
         * @param folder the folder whose stale connection should be released before draining
         */
        protected void forceFreshConnection(BackupFolder folder) {
            folder.close();        // releases the stale connection back to the pool
            closePooledConnections(); // drains the pool so getConnection() creates a fresh one
        }

        /**
         * Creates, opens, and returns a BackupFolder.
         * Based on {@code BackupImapStore.createAndOpenFolder()} (BackupImapStore.java:120-134)
         * with two BUG-011 fixes applied:
         * <ol>
         *   <li>The return value of {@link com.fsck.k9.mail.Folder#create} is now checked —
         *       if {@code false}, a {@link MessagingException} is thrown immediately rather
         *       than proceeding to {@code open()} which would always fail.</li>
         *   <li>After a successful CREATE, {@code open()} is retried up to
         *       {@link #MAX_CREATE_OPEN_RETRIES} times with exponential backoff (1s, 2s, 4s, 8s)
         *       between attempts. This handles Gmail's label-propagation gap: a freshly
         *       created Gmail label may return {@code NO [NONEXISTENT]} or {@code "Did not find
         *       message count"} on the first SELECT even though the CREATE command succeeded
         *       (BUG-013 widened budget / remediation 2).</li>
         * </ol>
         * The {@code IllegalArgumentException → MessagingException} re-wrap is preserved verbatim.
         */
        private @NonNull BackupFolder createAndOpenFolder(DataType type, @NonNull String label)
                throws MessagingException {
            try {
                BackupFolder folder = createBackupFolder(type, label);
                if (!folder.exists()) {
                    Log.i(TAG, "Label '" + label + "' does not exist yet. Creating.");
                    boolean created = folder.create(FolderType.HOLDS_MESSAGES);
                    if (!created) {
                        throw new MessagingException(
                                "Failed to create folder/label '" + label + "' on the server");
                    }
                    // Gmail: newly-created labels may not be immediately SELECTable.
                    // Retry open() with back-off to handle the propagation gap (BUG-011).
                    openWithRetryAfterCreate(folder);
                } else {
                    folder.open(Folder.OPEN_MODE_RW);
                }
                return folder;
            } catch (IllegalArgumentException e) {
                // thrown inside K9 — re-wrap verbatim (BackupImapStore.java:129-133)
                Log.e(TAG, "K9 error", e);
                throw new MessagingException(e.getMessage());
            }
        }

        /**
         * Attempts to open the given folder, retrying up to {@link #MAX_CREATE_OPEN_RETRIES}
         * times if the server reports one of the two known transitional failure states that
         * Gmail exhibits for a label that was just created but not yet fully propagated:
         *
         * <ol>
         *   <li><b>NONEXISTENT</b> — {@code NO [NONEXISTENT] Unknown Mailbox}: the label is not
         *       yet visible to SELECT at all (IMAP RFC 5530 response code).</li>
         *   <li><b>Did not find message count</b> — {@code MessagingException: Did not find
         *       message count during open}: the label now exists and is selectable, but the
         *       SELECT response has not yet populated the EXISTS count. This is the second
         *       transitional state observed in live Gmail testing after CREATE (BUG-013
         *       remediation 2).</li>
         * </ol>
         *
         * <p>Both conditions represent a freshly-created Gmail label that is not yet fully
         * SELECTable. All other exceptions are propagated immediately on the first occurrence.
         *
         * <p>Before each retry, {@link #forceFreshConnection(BackupFolder)} is called to close
         * the stale connection and drain the pool, forcing the next {@code open()} to establish
         * a brand-new IMAP session. Gmail only exposes a newly-created label to a fresh login;
         * retrying on the SAME pooled connection never sees the label (BUG-013 remediation 3).
         *
         * <p>Uses exponential backoff via {@link #getRetryDelayMs(int)} (BUG-013 fix): delays
         * between attempts are 1s, 2s, 4s, 8s, 8s (capped), giving a total inter-attempt
         * budget of ~23 s across 6 attempts. The wait is interruptible: on
         * {@link InterruptedException} the interrupt flag is restored and a
         * {@link MessagingException} is thrown immediately (AC-2).
         *
         * <p>When the folder already exists the caller uses {@code folder.open()} directly;
         * this method is only reached after a successful CREATE — there is NO added latency
         * on the fast path (AC-4).
         *
         * @param folder the folder to open
         * @throws MessagingException if the folder cannot be opened after all retries,
         *                            or if the thread is interrupted while sleeping
         */
        private void openWithRetryAfterCreate(BackupFolder folder) throws MessagingException {
            MessagingException lastException = null;
            for (int attempt = 1; attempt <= MAX_CREATE_OPEN_RETRIES; attempt++) {
                try {
                    folder.open(Folder.OPEN_MODE_RW);
                    return; // success — fast exit, no accumulated delay on success
                } catch (MessagingException e) {
                    String msg = e.getMessage();
                    // Two known transitional states for a freshly-created Gmail label:
                    //   1. "NONEXISTENT" — label not yet visible to SELECT (phase 1)
                    //   2. "did not find message count" — label selectable but EXISTS not
                    //      yet populated in the SELECT response (phase 2, BUG-013 rem. 2)
                    boolean isFolderNotReadyYet = msg != null && (
                            msg.toUpperCase(java.util.Locale.US).contains("NONEXISTENT") ||
                            msg.toLowerCase(java.util.Locale.US).contains("did not find message count"));
                    if (!isFolderNotReadyYet) {
                        // Genuinely fatal error — do not retry; propagate immediately (AC-4).
                        throw e;
                    }
                    lastException = e;
                    if (attempt < MAX_CREATE_OPEN_RETRIES) {
                        long delayMs = getRetryDelayMs(attempt);
                        Log.w(TAG, "Folder '" + folder.getName() +
                                "' not selectable yet after CREATE (attempt " + attempt + "/" +
                                MAX_CREATE_OPEN_RETRIES + "); draining pool and retrying in " +
                                delayMs + " ms");
                        // BUG-013 remediation 3: drain the pool before sleeping so the next
                        // open() obtains a FRESH connection (new login) — Gmail only sees the
                        // newly-created label on a connection opened AFTER the CREATE.
                        forceFreshConnection(folder);
                        try {
                            Thread.sleep(delayMs);
                        } catch (InterruptedException ie) {
                            // Restore interrupt flag and abort promptly (AC-2 — cancellable).
                            Thread.currentThread().interrupt();
                            throw new MessagingException(
                                    "Interrupted while waiting to retry folder open after CREATE",
                                    ie);
                        }
                    }
                }
            }
            throw new MessagingException(
                    "Folder '" + folder.getName() + "' was created but is still not selectable " +
                    "after " + MAX_CREATE_OPEN_RETRIES + " attempt(s). " +
                    "Last error: " + (lastException != null ? lastException.getMessage() : "unknown"),
                    lastException);
        }

        // -------------------------------------------------------------------------
        // BackupFolder inner class — verbatim from BackupImapStore.BackupFolder
        // -------------------------------------------------------------------------

        /**
         * Verbatim from {@code BackupImapStore.BackupFolder} (BackupImapStore.java:140-197).
         */
        class BackupFolder extends ImapFolder {
            private final DataType type;

            BackupFolder(ImapStore store, String name, DataType type) {
                super(store, name);
                this.type = type;
            }

            /**
             * Retrieves messages matching the given criteria.
             * Verbatim from {@code BackupImapStore.BackupFolder.getMessages(int, boolean, Date)}
             * (BackupImapStore.java:148-186).
             */
            public List<ImapMessage> getMessagesInternal(final int max, final boolean flagged,
                                                         final Date since)
                    throws MessagingException {
                if (LOCAL_LOGV)
                    Log.v(TAG, String.format(ENGLISH, "getMessages(%d, %b, %s)", max, flagged, since));

                final List<ImapMessage> messages;
                final ImapSearcher searcher = new ImapSearcher() {
                    @Override
                    public List<ImapResponse> search() throws IOException, MessagingException {
                        return executeSimpleCommand(buildSearchQuery(type, since, flagged));
                    }
                };

                final List<ImapMessage> msgs = search(searcher, null);

                Log.i(TAG, "Found " + msgs.size() + " msgs" +
                        (since == null ? "" : " (since " + since + ")"));
                if (max > 0 && msgs.size() > max) {
                    if (LOCAL_LOGV) Log.v(TAG, "Fetching envelopes");

                    FetchProfile fp = new FetchProfile();
                    fp.add(FetchProfile.Item.DATE);
                    fetch(msgs, fp, null);

                    if (LOCAL_LOGV) Log.v(TAG, "Sorting");
                    sort(msgs, MessageComparator.INSTANCE);
                    if (LOCAL_LOGV) Log.v(TAG, "Sorting done");

                    messages = new ArrayList<ImapMessage>(max);
                    messages.addAll(msgs.subList(0, max));
                } else {
                    messages = msgs;
                }

                Collections.reverse(messages);

                return messages;
            }

            /* package */ String buildSearchQuery(DataType dataType, Date since, boolean flagged) {
                final StringBuilder sb = new StringBuilder("UID SEARCH 1:*")
                        .append(' ')
                        .append(String.format(ENGLISH, "(HEADER %s \"%s\")",
                                Headers.DATATYPE.toUpperCase(ENGLISH), dataType))
                        .append(" UNDELETED");
                if (since != null) sb.append(" SENTSINCE ").append(RFC3501_DATE.get().format(since));
                if (flagged) sb.append(" FLAGGED");
                return sb.toString().trim();
            }
        }

        // -------------------------------------------------------------------------
        // MessageComparator — verbatim from BackupImapStore (BackupImapStore.java:199-208)
        // -------------------------------------------------------------------------

        static class MessageComparator implements Comparator<Message> {
            static final MessageComparator INSTANCE = new MessageComparator();
            static final Date EARLY = new Date(0);

            public int compare(final Message m1, final Message m2) {
                final Date d1 = m1 == null ? EARLY :
                        m1.getSentDate() != null ? m1.getSentDate() : EARLY;
                final Date d2 = m2 == null ? EARLY :
                        m2.getSentDate() != null ? m2.getSentDate() : EARLY;
                return d2.compareTo(d1);
            }
        }
    }
}
