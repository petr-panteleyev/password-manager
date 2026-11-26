// Copyright (c) Petr Panteleyev
// SPDX-License-Identifier: MIT
package org.panteleyev.pwdmanager.bundles;

import org.panteleyev.pwdmanager.model.FieldType;
import org.panteleyev.util.StringBundle;

@SuppressWarnings("unused")
public class FieldTypeBundle_ru_RU extends StringBundle {
    @Override
    protected Object[][] getContents() {
        return new Object[][]{
                {FieldType.CREDIT_CARD_NUMBER.name(), "Номер кредитной карты"},
                {FieldType.EMAIL.name(), "E-mail"},
                {FieldType.HIDDEN.name(), "Скрытая строка"},
                {FieldType.LINK.name(), "Веб-адрес"},
                {FieldType.LONG_PASSWORD.name(), "Длинный пароль"},
                {FieldType.PIN.name(), "Пин код"},
                {FieldType.SHORT_PASSWORD.name(), "Короткий пароль"},
                {FieldType.STRING.name(), "Строка"},
                {FieldType.UNIX_PASSWORD.name(), "Пароль UNIX"},
                {FieldType.CARD_TYPE.name(), "Тип карты"},
                {FieldType.DATE.name(), "Дата"},
                {FieldType.EXPIRATION_MONTH.name(), "Месяц окончания"},
                {FieldType.TOTP_CODE.name(), "Код для TOTP"}
        };
    }
}
