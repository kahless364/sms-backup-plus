/*
 * Copyright (c) 2026 SMS Backup+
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

import androidx.annotation.Nullable;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * U-088: the mail server has refused a message. Its final (tagged) reply to the message's
 * {@code APPEND} was not {@code OK}. Nothing else has this type: not a refused {@code SELECT},
 * {@code NOOP} or search, not a refused login, not an I/O error (CNTR-MODERNIZATION-007, Rule 6).
 *
 * <p>Consumers tell it by type, never by text (Rule 2). It carries the server's free text, filtered
 * and ready to show, or says that there is none. The exception's own message is that of every
 * {@link MailException}: the text of its cause, which goes to the device log and is never shown.
 */
public class MessageRefusedException extends MailException {

    /** The longest text that is shown, in UTF-16 units; the last one is then an ellipsis. */
    static final int MAX_SHOWN = 200;

    private static final String ELLIPSIS = "\u2026";

    private final String serverText;

    /**
     * @param serverText the server's free text as {@link #textToShow} gives it, or null when there is none
     * @param cause      the library's exception with the command and the whole reply, for the device log
     */
    public MessageRefusedException(@Nullable String serverText, @Nullable Throwable cause) {
        super(cause);
        this.serverText = serverText;
    }

    /** @return the server's free text, filtered and ready to show, or null when it gave none */
    @Nullable
    public String getServerText() {
        return serverText;
    }

    /**
     * The one filter between the server's words and the screen, in this order. Control, format, line,
     * paragraph and space characters, and a surrogate without its partner, become one space each run,
     * and the ends are trimmed. The account's user name is replaced by an ellipsis, in any case of its
     * letters; it is searched as the text has it, so a name with characters outside ASCII is not found
     * in a text that was sent as UTF-8 (the library reads one character for each byte), and a name
     * written in another form is not found. A text longer than {@link #MAX_SHOWN} UTF-16 units is cut
     * so that it has at most that many and ends in an ellipsis; no surrogate pair is split.
     *
     * @param raw      what followed the status word and the optional code in brackets, or null
     * @param userName the account's user name; null or empty replaces nothing
     * @return the text to show, or null when nothing is left
     */
    @Nullable
    static String textToShow(@Nullable String raw, @Nullable String userName) {
        if (raw == null) return null;
        final StringBuilder clean = new StringBuilder(raw.length());
        boolean afterSpace = true;
        for (int i = 0; i < raw.length(); ) {
            final int c = raw.codePointAt(i);
            i += Character.charCount(c);
            if (isSpaceOrNotShown(c)) {
                if (!afterSpace) clean.append(' ');
                afterSpace = true;
            } else {
                clean.appendCodePoint(c);
                afterSpace = false;
            }
        }
        String text = clean.toString().trim();
        if (userName != null && !userName.isEmpty()) {
            text = Pattern.compile(Pattern.quote(userName), Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE)
                    .matcher(text).replaceAll(Matcher.quoteReplacement(ELLIPSIS));
        }
        if (text.length() > MAX_SHOWN) {
            int end = MAX_SHOWN - 1;
            if (Character.isHighSurrogate(text.charAt(end - 1))) end--;
            text = text.substring(0, end) + ELLIPSIS;
        }
        return text.isEmpty() ? null : text;
    }

    /** Unicode Cc, Cf, Zl, Zp and Zs, and a surrogate without its partner. */
    private static boolean isSpaceOrNotShown(int c) {
        switch (Character.getType(c)) {
            case Character.CONTROL:
            case Character.FORMAT:
            case Character.LINE_SEPARATOR:
            case Character.PARAGRAPH_SEPARATOR:
            case Character.SPACE_SEPARATOR:
            case Character.SURROGATE:
                return true;
            default:
                return false;
        }
    }
}
