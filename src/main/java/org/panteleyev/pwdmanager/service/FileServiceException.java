// Copyright (c) Petr Panteleyev
// SPDX-License-Identifier: MIT
package org.panteleyev.pwdmanager.service;

public class FileServiceException extends Exception {

    public enum Reason {
        FILE_NOT_FOUND,
        DECRYPTION_ERROR,
        ENCRYPTION_ERROR,
        SERIALIZATION_ERROR,
        UNKNOWN
    }

    private final Reason reason;
    private final String userMessage;

    public FileServiceException(Reason reason, String filePath, String message, Throwable cause) {
        super(message, cause);
        this.reason = reason;
        this.userMessage = buildUserMessage(reason, filePath, message);
    }

    public Reason getReason() {
        return reason;
    }

    public String getUserMessage() {
        return userMessage;
    }

    private static String buildUserMessage(Reason reason, String filePath, String detail) {
        var sb = new StringBuilder();
        if (filePath != null) {
            sb.append(filePath).append(": ");
        }
        sb.append(detail);
        return sb.toString();
    }
}
