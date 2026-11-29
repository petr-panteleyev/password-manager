// Copyright (c) Petr Panteleyev
// SPDX-License-Identifier: MIT
package org.panteleyev.pwdmanager.service;

import javafx.scene.input.Clipboard;
import javafx.scene.input.DataFormat;

import java.time.Duration;
import java.util.Map;
import java.util.Timer;
import java.util.TimerTask;
import java.util.UUID;

import static java.util.Objects.requireNonNull;
import static javafx.application.Platform.runLater;
import static org.panteleyev.pwdmanager.settings.Settings.settings;

public final class ClipboardService {
    public static final DataFormat UUID_DATA_FORMAT =
            new DataFormat("application/x-org-panteleyev-password-manager-uuid");
    public static final DataFormat VALUE_DATA_FORMAT =
            new DataFormat("application/x-org-panteleyev-password-manager-value");

    private static final Map<DataFormat, Object> EMPTY_CONTENT = Map.of(DataFormat.PLAIN_TEXT, "");

    private static final class CleanupTimerTask extends TimerTask {
        @Override
        public void run() {
            runLater(() -> {
                if (CLIPBOARD.hasContent(VALUE_DATA_FORMAT)) {
                    CLIPBOARD.setContent(EMPTY_CONTENT);
                }
            });
        }
    }

    private static final ClipboardService CLIPBOARD_SERVICE = new ClipboardService();
    private static final Clipboard CLIPBOARD = Clipboard.getSystemClipboard();

    private final Timer cleanupTimer = new Timer(true);
    private TimerTask cleanupTimerTask = new CleanupTimerTask();

    private ClipboardService() {
    }

    public static ClipboardService clipboard() {
        return CLIPBOARD_SERVICE;
    }

    public boolean hasUuid() {
        return CLIPBOARD.hasContent(UUID_DATA_FORMAT);
    }

    public UUID getUuid() {
        if (!(CLIPBOARD.getContent(UUID_DATA_FORMAT) instanceof String str)) return null;

        try {
            return UUID.fromString(str);
        } catch (Exception ex) {
            return null;
        }
    }

    public void putUuid(UUID uuid) {
        requireNonNull(uuid, "record must not be null");
        CLIPBOARD.setContent(Map.of(UUID_DATA_FORMAT, uuid.toString()));
    }

    public void putString(String value, boolean clear) {
        CLIPBOARD.setContent(Map.of(
                DataFormat.PLAIN_TEXT, value == null ? "" : value,
                VALUE_DATA_FORMAT, "true"
        ));

        synchronized (cleanupTimer) {
            cleanupTimerTask.cancel();
            if (clear || settings().getClearClipboardForUnmasked()) {
                cleanupTimerTask = new CleanupTimerTask();
                var delay = Duration.ofSeconds(settings().getClearClipboardSeconds()).toMillis();
                cleanupTimer.schedule(cleanupTimerTask, delay);
            }
        }
    }

    public void onExit() {
        if (CLIPBOARD.hasContent(VALUE_DATA_FORMAT) || CLIPBOARD.hasContent(UUID_DATA_FORMAT)) {
            CLIPBOARD.setContent(EMPTY_CONTENT);
        }
    }
}
