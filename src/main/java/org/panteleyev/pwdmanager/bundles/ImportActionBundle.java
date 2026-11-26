// Copyright (c) Petr Panteleyev
// SPDX-License-Identifier: MIT
package org.panteleyev.pwdmanager.bundles;

import org.panteleyev.pwdmanager.model.ImportAction;
import org.panteleyev.util.StringBundle;

public class ImportActionBundle extends StringBundle {
    @Override
    protected Object[][] getContents() {
        return new Object[][]{
                {ImportAction.ADD.name(), "Add"},
                {ImportAction.DELETE.name(), "Delete"},
                {ImportAction.REPLACE.name(), "Replace"},
                {ImportAction.RESTORE.name(), "Restore"},
                {ImportAction.SKIP.name(), "Skip"}
        };
    }
}
