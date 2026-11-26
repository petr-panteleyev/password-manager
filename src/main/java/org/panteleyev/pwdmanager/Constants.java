// Copyright (c) Petr Panteleyev
// SPDX-License-Identifier: MIT
package org.panteleyev.pwdmanager;

import javafx.stage.FileChooser;
import org.panteleyev.pwdmanager.bundles.UiBundle;
import org.panteleyev.util.StringBundle;

import java.util.ResourceBundle;

import static java.util.ResourceBundle.getBundle;
import static org.panteleyev.util.StringBundle.getStringBundle;

public final class Constants {
    public static final ResourceBundle BUILD_INFO_BUNDLE = getBundle("buildInfo");
    public static final StringBundle UI_BUNDLE = getStringBundle(UiBundle.class.getCanonicalName());

    public static final String APP_TITLE = "Password Manager";
    public static final String MASK = "*****";

    public static final FileChooser.ExtensionFilter EXTENSION_FILTER =
            new FileChooser.ExtensionFilter("Password Manager Files", "*.pwd");

    private Constants() {
    }
}
