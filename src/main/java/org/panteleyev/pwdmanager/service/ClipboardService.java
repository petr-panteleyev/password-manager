// Copyright (c) Petr Panteleyev
// SPDX-License-Identifier: MIT
package org.panteleyev.pwdmanager.service;

import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import org.panteleyev.pwdmanager.model.WalletRecord;

import java.util.UUID;

import static java.util.Objects.requireNonNull;

public final class ClipboardService {

    public boolean isClipboardHasRecord() {
        return Clipboard.getSystemClipboard().hasContent(WalletRecord.DATA_FORMAT);
    }

    public UUID getClipboardUuid() {
        var clipboard = Clipboard.getSystemClipboard();
        var content = clipboard.getContent(WalletRecord.DATA_FORMAT);
        return content instanceof UUID uuid ? uuid : null;
    }

    public void putRecordToClipboard(WalletRecord record) {
        requireNonNull(record, "record must not be null");

        var clipboard = Clipboard.getSystemClipboard();
        var content = new ClipboardContent();
        content.put(WalletRecord.DATA_FORMAT, record.uuid());
        clipboard.setContent(content);
    }
}
