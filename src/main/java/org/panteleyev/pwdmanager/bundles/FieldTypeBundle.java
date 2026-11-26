// Copyright (c) Petr Panteleyev
// SPDX-License-Identifier: MIT
package org.panteleyev.pwdmanager.bundles;

import org.panteleyev.pwdmanager.model.FieldType;
import org.panteleyev.util.StringBundle;

public class FieldTypeBundle extends StringBundle {
    @Override
    protected Object[][] getContents() {
        return new Object[][]{
                {FieldType.CREDIT_CARD_NUMBER.name(), "Credit Card Number"},
                {FieldType.EMAIL.name(), "E-mail"},
                {FieldType.HIDDEN.name(), "Hidden String"},
                {FieldType.LINK.name(), "Web Link"},
                {FieldType.LONG_PASSWORD.name(), "Long Password"},
                {FieldType.PIN.name(), "PIN code"},
                {FieldType.SHORT_PASSWORD.name(), "Short Password"},
                {FieldType.STRING.name(), "String"},
                {FieldType.UNIX_PASSWORD.name(), "UNIX Password"},
                {FieldType.CARD_TYPE.name(), "Card Type"},
                {FieldType.DATE.name(), "Date"},
                {FieldType.EXPIRATION_MONTH.name(), "Expiration Month"},
                {FieldType.TOTP_CODE.name(), "TOTP Code"}
        };
    }
}
