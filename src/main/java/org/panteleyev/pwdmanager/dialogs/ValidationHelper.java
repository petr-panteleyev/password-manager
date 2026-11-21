// Copyright © 2026 Petr Panteleyev
// SPDX-License-Identifier: BSD-2-Clause
package org.panteleyev.pwdmanager.dialogs;

import javafx.scene.control.Control;
import javafx.scene.control.TextField;
import org.controlsfx.validation.ValidationResult;
import org.controlsfx.validation.ValidationSupport;

public final class ValidationHelper {
    public static void registerNotEmptyValidator(ValidationSupport vs, TextField field) {
        vs.registerValidator(field, (Control c, String _) ->
                ValidationResult.fromErrorIf(c, null, field.getText().isEmpty()));
    }

    private ValidationHelper() {
    }
}
