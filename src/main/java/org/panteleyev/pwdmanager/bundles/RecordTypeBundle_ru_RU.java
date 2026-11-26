// Copyright (c) Petr Panteleyev
// SPDX-License-Identifier: MIT
package org.panteleyev.pwdmanager.bundles;

import org.panteleyev.pwdmanager.model.RecordType;
import org.panteleyev.util.StringBundle;

@SuppressWarnings("unused")
public class RecordTypeBundle_ru_RU extends StringBundle {
    @Override
    protected Object[][] getContents() {
        return new Object[][]{
                {RecordType.CAR.name(), "Автомобиль"},
                {RecordType.CREDIT_CARD.name(), "Кредитная карта"},
                {RecordType.EMAIL.name(), "E-Mail"},
                {RecordType.EMPTY.name(), "Пустая"},
                {RecordType.GLASSES.name(), "Очки"},
                {RecordType.PASSPORT.name(), "Паспорт"},
                {RecordType.PASSWORD.name(), "Пароль"}
        };
    }
}
