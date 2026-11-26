// Copyright (c) Petr Panteleyev
// SPDX-License-Identifier: MIT
package org.panteleyev.pwdmanager.model;

import org.panteleyev.pwdmanager.bundles.FieldTypeBundle;
import org.panteleyev.util.StringBundle;

import static org.panteleyev.util.StringBundle.getStringBundle;

public enum FieldType {
    STRING,
    HIDDEN(true),
    EMAIL,
    CREDIT_CARD_NUMBER,
    LINK,
    PIN(true),
    UNIX_PASSWORD(true),
    SHORT_PASSWORD(true),
    LONG_PASSWORD(true),
    CARD_TYPE,
    DATE,
    EXPIRATION_MONTH,
    TOTP_CODE(true);

    private static final StringBundle BUNDLE = getStringBundle(FieldTypeBundle.class.getCanonicalName());

    private final boolean masked;

    FieldType() {
        this(false);
    }

    FieldType(boolean masked) {
        this.masked = masked;
    }

    @Override
    public String toString() {
        return BUNDLE.get(this);
    }

    public boolean isMasked() {
        return masked;
    }
}
