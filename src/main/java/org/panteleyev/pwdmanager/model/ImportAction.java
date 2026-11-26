// Copyright (c) Petr Panteleyev
// SPDX-License-Identifier: MIT
package org.panteleyev.pwdmanager.model;

import org.panteleyev.pwdmanager.bundles.ImportActionBundle;
import org.panteleyev.util.StringBundle;

import static org.panteleyev.util.StringBundle.getStringBundle;

public enum ImportAction {
    SKIP,
    REPLACE,
    ADD,
    DELETE,
    RESTORE;

    private static final StringBundle BUNDLE = getStringBundle(ImportActionBundle.class.getCanonicalName());

    @Override
    public String toString() {
        return BUNDLE.get(this);
    }
}
