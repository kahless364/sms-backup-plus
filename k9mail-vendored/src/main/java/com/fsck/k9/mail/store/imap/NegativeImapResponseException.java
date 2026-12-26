package com.fsck.k9.mail.store.imap;

import com.fsck.k9.mail.MessagingException;

// U-088 (see NOTICE): public, so that the app can name the nested RefusedAppend.
public class NegativeImapResponseException extends MessagingException {
    private static final long serialVersionUID = 3725007182205882394L;


    private final String alertText;


    public NegativeImapResponseException(String message, String alertText) {
        super(message, true);
        this.alertText = alertText;
    }

    public String getAlertText() {
        return alertText;
    }

    /**
     * U-088 (see NOTICE): the server's final (tagged) reply to an APPEND was not OK. ImapFolder.appendMessages
     * throws it at that one place, and nothing else does, so that a caller can tell a refused message from
     * every other refused command by type.
     */
    public static final class RefusedAppend extends NegativeImapResponseException {
        private static final long serialVersionUID = 1L;

        private final String responseText;

        RefusedAppend(String message, ImapResponse response) {
            super(message, AlertResponse.getAlertText(response));
            this.responseText = freeText(response);
        }

        /**
         * The reply's free text: what follows the status word NO or BAD and an optional response code in
         * brackets, as the parser has read it (one character for each byte, up to the end of the line).
         * Null when there is none, and for a reply with another status word.
         */
        public String getResponseText() {
            return responseText;
        }

        static String freeText(ImapResponse response) {
            if (response.size() < 2) {
                return null;
            }
            Object status = response.get(0);
            if (!ImapResponseParser.equalsIgnoreCase(status, Responses.NO) &&
                    !ImapResponseParser.equalsIgnoreCase(status, Responses.BAD)) {
                return null;
            }
            int text = response.get(1) instanceof ImapList ? 2 : 1;
            if (response.size() != text + 1 || !(response.get(text) instanceof String)) {
                return null;
            }
            return (String) response.get(text);
        }
    }
}
