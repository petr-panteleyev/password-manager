// Copyright (c) Petr Panteleyev
// SPDX-License-Identifier: MIT
package org.panteleyev.pwdmanager.settings;

import org.panteleyev.xml.XMLEventReaderWrapper;
import org.panteleyev.xml.XMLStreamWriterWrapper;

import javax.xml.namespace.QName;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static java.util.Objects.requireNonNull;

final class GeneralSettings {
    private static final QName ROOT = new QName("settings");

    enum Setting {
        CURRENT_FILE("currentFile", ""),
        CLEAR_CLIBOARD_FOR_UNMASKED("clearClipboardForUmmasked", false),
        CLEAR_CLIPBOARD_SECONDS("clearClipboardSeconds", 30);

        private final String elementName;
        private final Object defaultValue;

        Setting(String elementName, Object defaultValue) {
            this.elementName = elementName;
            this.defaultValue = defaultValue;
        }

        public QName getElementName() {
            return new QName(elementName);
        }

        public Object getDefaultValue() {
            return defaultValue;
        }
    }

    private final Map<Setting, Object> settings = new ConcurrentHashMap<>();

    @SuppressWarnings("unchecked")
    <T> T get(Setting key) {
        return (T) settings.computeIfAbsent(key, _ -> key.getDefaultValue());
    }

    void put(Setting key, Object value) {
        settings.put(key, requireNonNull(value));
    }

    void save(OutputStream out) {
        try (var w = XMLStreamWriterWrapper.newInstance(out)) {
            w.document(ROOT, () -> {
                for (var key : Setting.values()) {
                    w.textElement(key.getElementName(), get(key).toString());
                }
            });
        }
    }

    void load(InputStream in) {
        try (var reader = XMLEventReaderWrapper.newInstance(in)) {
            while (reader.hasNext()) {
                var event = reader.nextEvent();

                for (var key : Setting.values()) {
                    event.ifStartElement(key.getElementName(), _ -> {
                        var value = reader.getElementValue(key.getDefaultValue());
                        if (value != null) {
                            settings.put(key, value);
                        }
                    });
                }
            }
        }
    }
}
