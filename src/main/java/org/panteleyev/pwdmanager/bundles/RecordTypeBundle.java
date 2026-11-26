// Copyright (c) Petr Panteleyev
// SPDX-License-Identifier: MIT
package org.panteleyev.pwdmanager.bundles;

import org.panteleyev.pwdmanager.model.RecordType;
import org.panteleyev.util.StringBundle;

public class RecordTypeBundle extends StringBundle {
    @Override
    protected Object[][] getContents() {
        return new Object[][]{
                {RecordType.CAR.name(), "Car"},
                {RecordType.CREDIT_CARD.name(), "Credit card"},
                {RecordType.EMAIL.name(), "E-Mail"},
                {RecordType.EMPTY.name(), "Empty"},
                {RecordType.GLASSES.name(), "Glasses"},
                {RecordType.PASSPORT.name(), "Passport"},
                {RecordType.PASSWORD.name(), "Password"}
        };
    }
}
