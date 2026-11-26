// Copyright (c) Petr Panteleyev
// SPDX-License-Identifier: MIT
package org.panteleyev.pwdmanager.bundles;

import org.panteleyev.pwdmanager.model.ImportAction;
import org.panteleyev.util.StringBundle;

@SuppressWarnings("unused")
public class ImportActionBundle_ru_RU extends StringBundle {
    @Override
    protected Object[][] getContents() {
        return new Object[][]{
                {ImportAction.ADD.name(), "Добавить"},
                {ImportAction.DELETE.name(), "Удалить"},
                {ImportAction.REPLACE.name(), "Заменить"},
                {ImportAction.RESTORE.name(), "Восстановить"},
                {ImportAction.SKIP.name(), "Пропустить"}
        };
    }
}
