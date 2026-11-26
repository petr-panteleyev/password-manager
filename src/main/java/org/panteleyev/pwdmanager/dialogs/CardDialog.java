// Copyright (c) Petr Panteleyev
// SPDX-License-Identifier: MIT
package org.panteleyev.pwdmanager.dialogs;

import javafx.application.Platform;
import org.panteleyev.fx.Controller;
import org.panteleyev.pwdmanager.bundles.I18N;
import org.panteleyev.pwdmanager.model.Card;
import org.panteleyev.pwdmanager.model.RecordType;

import static java.util.Objects.requireNonNull;
import static javafx.scene.control.ButtonType.OK;
import static org.panteleyev.fx.factories.StringFactory.COLON;
import static org.panteleyev.pwdmanager.Constants.UI_BUNDLE;

public final class CardDialog extends RecordDialog {
    private final RecordType defaultType;

    public CardDialog(Controller owner, RecordType defaultType) {
        super(owner);
        this.defaultType = requireNonNull(defaultType);
        initialize();
    }

    private void initialize() {
        setTitle(UI_BUNDLE.get(I18N.CARD));
        createDefaultButtons(UI_BUNDLE);

        initLists();
        setTypeLabelText(UI_BUNDLE.get(I18N.I18N_TYPE, COLON));

        getNameEdit().setText("");
        getTypeList().getSelectionModel().select(defaultType);
        getPictureList().getSelectionModel().select(RecordType.PASSWORD.getPicture());

        setResultConverter(buttonType -> {
            if (OK.equals(buttonType)) {
                var type = getTypeList().getSelectionModel().getSelectedItem();
                return new Card(
                        getNameEdit().getText(),
                        getPictureList().getSelectionModel().getSelectedItem(),
                        type.getFieldSet()
                );
            } else {
                return null;
            }
        });

        Platform.runLater(this::setupValidator);
        Platform.runLater(getNameEdit()::requestFocus);
    }
}
