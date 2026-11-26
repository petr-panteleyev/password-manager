// Copyright (c) Petr Panteleyev
// SPDX-License-Identifier: MIT
package org.panteleyev.pwdmanager.model;

import javafx.scene.image.Image;
import org.panteleyev.pwdmanager.bundles.I18N;
import org.panteleyev.pwdmanager.bundles.RecordTypeBundle;
import org.panteleyev.util.StringBundle;

import java.time.LocalDate;
import java.util.List;

import static org.panteleyev.pwdmanager.Constants.UI_BUNDLE;
import static org.panteleyev.util.StringBundle.getStringBundle;

public enum RecordType {
    EMPTY(Picture.GENERIC, List.of()),
    CREDIT_CARD(Picture.CREDIT_CARD, List.of(
            new Field(FieldType.STRING, UI_BUNDLE.get(I18N.CARD_PROVIDER), ""),
            new Field(FieldType.CARD_TYPE, UI_BUNDLE.get(I18N.CARD_TYPE), CardType.OTHER),
            new Field(FieldType.CREDIT_CARD_NUMBER, UI_BUNDLE.get(I18N.CARD_NUMBER), ""),
            new Field(FieldType.EXPIRATION_MONTH, UI_BUNDLE.get(I18N.EXPIRATION_DATE), LocalDate.now()),
            new Field(FieldType.PIN, "PIN", ""),
            new Field(FieldType.STRING, UI_BUNDLE.get(I18N.NAME_ON_CARD), ""),
            new Field(FieldType.STRING, UI_BUNDLE.get(I18N.I18N_PHONE_NUMBER), ""),
            new Field(FieldType.HIDDEN, "CVC#", ""),
            new Field(FieldType.STRING, UI_BUNDLE.get(I18N.I18N_LOGIN), ""),
            new Field(FieldType.LONG_PASSWORD, UI_BUNDLE.get(I18N.I18N_PASSWORD), "")
    )),
    CAR(Picture.AUTO, List.of(
            new Field(FieldType.STRING, UI_BUNDLE.get(I18N.I18N_TITLE_1), ""),
            new Field(FieldType.STRING, "VIN", ""),
            new Field(FieldType.STRING, UI_BUNDLE.get(I18N.I18N_PASSPORT), ""),
            new Field(FieldType.STRING, UI_BUNDLE.get(I18N.I18N_REGISTRATION), ""),
            new Field(FieldType.STRING, UI_BUNDLE.get(I18N.I18N_ENGINE), ""),
            new Field(FieldType.STRING, UI_BUNDLE.get(I18N.CAR_BODY), ""),
            new Field(FieldType.STRING, UI_BUNDLE.get(I18N.I18N_PLATE), "")
    )),
    GLASSES(Picture.GLASSES, List.of(
            new Field(FieldType.STRING, "Right (O.D.) SPH", ""),
            new Field(FieldType.STRING, "Right CYL", ""),
            new Field(FieldType.HIDDEN, "Right AXIS", ""),
            new Field(FieldType.STRING, "Left (O.S.) SPH", ""),
            new Field(FieldType.STRING, "Left CYL", ""),
            new Field(FieldType.STRING, "Left AXIS", ""),
            new Field(FieldType.STRING, "Pupil Distance (mm)", ""),
            new Field(FieldType.STRING, "Doctor's Name", ""),
            new Field(FieldType.STRING, "Doctor's Phone #", ""),
            new Field(FieldType.STRING, "Other Information", "")
    )),
    PASSPORT(Picture.PASSPORT, List.of(
            new Field(FieldType.STRING, UI_BUNDLE.get(I18N.I18N_TITLE_1), ""),
            new Field(FieldType.STRING, UI_BUNDLE.get(I18N.I18N_NUMBER), ""),
            new Field(FieldType.STRING, UI_BUNDLE.get(I18N.ISSUED), ""),
            new Field(FieldType.STRING, UI_BUNDLE.get(I18N.I18N_VALID_UNTIL), ""),
            new Field(FieldType.STRING, UI_BUNDLE.get(I18N.ISSUER), "")
    )),
    EMAIL(Picture.EMAIL, List.of(
            new Field(FieldType.STRING, UI_BUNDLE.get(I18N.I18N_SYSTEM), ""),
            new Field(FieldType.EMAIL, "E-Mail", ""),
            new Field(FieldType.STRING, UI_BUNDLE.get(I18N.I18N_LOGIN), ""),
            new Field(FieldType.LONG_PASSWORD, UI_BUNDLE.get(I18N.I18N_PASSWORD), ""),
            new Field(FieldType.STRING, "IMAP", ""),
            new Field(FieldType.STRING, "IMAP Port", ""),
            new Field(FieldType.STRING, "SMTP", ""),
            new Field(FieldType.STRING, "SMTP Port", "")
    )),
    PASSWORD(Picture.GENERIC, List.of(
            new Field(FieldType.STRING, UI_BUNDLE.get(I18N.I18N_SYSTEM), ""),
            new Field(FieldType.STRING, UI_BUNDLE.get(I18N.I18N_LOGIN), ""),
            new Field(FieldType.LONG_PASSWORD, UI_BUNDLE.get(I18N.I18N_PASSWORD), ""),
            new Field(FieldType.LINK, "URL", "")
    ));

    private static final StringBundle BUNDLE = getStringBundle(RecordTypeBundle.class.getCanonicalName());

    private final Picture picture;
    private final List<Field> fieldSet;

    RecordType(Picture picture, List<Field> fieldSet) {
        this.picture = picture;
        this.fieldSet = fieldSet;
    }

    public String getName() {
        return BUNDLE.get(this);
    }

    public Picture getPicture() {
        return picture;
    }

    public Image getImage() {
        return picture.getImage();
    }

    public List<Field> getFieldSet() {
        return fieldSet;
    }
}
