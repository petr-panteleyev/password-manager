// Copyright (c) Petr Panteleyev
// SPDX-License-Identifier: MIT
package org.panteleyev.pwdmanager.settings;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.ColorPicker;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TabPane;
import javafx.scene.control.TextField;
import javafx.scene.text.Font;
import org.controlsfx.dialog.FontSelectorDialog;
import org.controlsfx.validation.ValidationSupport;
import org.panteleyev.fx.BaseDialog;
import org.panteleyev.fx.Controller;
import org.panteleyev.pwdmanager.bundles.I18N;
import org.panteleyev.pwdmanager.model.FieldType;
import org.panteleyev.pwdmanager.model.ImportAction;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import static javafx.collections.FXCollections.observableArrayList;
import static javafx.scene.control.ButtonType.OK;
import static org.panteleyev.fx.Controller.SKIP;
import static org.panteleyev.fx.factories.BoxFactory.hBox;
import static org.panteleyev.fx.factories.BoxFactory.vBox;
import static org.panteleyev.fx.factories.ButtonFactory.button;
import static org.panteleyev.fx.factories.CheckBoxFactory.checkBox;
import static org.panteleyev.fx.factories.LabelFactory.label;
import static org.panteleyev.fx.factories.StringFactory.COLON;
import static org.panteleyev.fx.factories.StringFactory.ELLIPSIS;
import static org.panteleyev.fx.factories.StringFactory.string;
import static org.panteleyev.fx.factories.TabFactory.tab;
import static org.panteleyev.fx.factories.TextFieldFactory.textField;
import static org.panteleyev.fx.factories.TitledPaneFactory.titledPane;
import static org.panteleyev.fx.factories.grid.GridCell.gridCell;
import static org.panteleyev.fx.factories.grid.GridPaneFactory.gridPane;
import static org.panteleyev.fx.factories.grid.GridRow.gridRow;
import static org.panteleyev.pwdmanager.Constants.UI_BUNDLE;
import static org.panteleyev.pwdmanager.Styles.BIG_SPACING;
import static org.panteleyev.pwdmanager.Styles.SMALL_SPACING;
import static org.panteleyev.pwdmanager.Styles.STYLE_GRID_PANE;
import static org.panteleyev.pwdmanager.settings.Settings.settings;

public final class SettingsDialog extends BaseDialog<ButtonType> {
    private final ComboBox<FieldType> typeComboBox = new ComboBox<>();

    private final CheckBox digitsCheckBox = checkBox(UI_BUNDLE.get(I18N.DIGITS));
    private final CheckBox upperCaseCheckBox = checkBox(UI_BUNDLE.get(I18N.UPPER_CASE));
    private final CheckBox lowerCaseCheckBox = checkBox(UI_BUNDLE.get(I18N.LOWER_CASE));
    private final CheckBox symbolsCheckBox = checkBox(UI_BUNDLE.get(I18N.SYMBOLS));
    private final ComboBox<Integer> lengthComboBox = new ComboBox<>();

    // Clipboard
    private final CheckBox clearNotMaskedValuesCheckBox = checkBox(UI_BUNDLE.get(I18N.CLEAR_NOT_MASKED_DATA));
    private final ChoiceBox<Integer> clearClipboardSecondsBox =
            new ChoiceBox<>(observableArrayList(5, 10, 15, 20, 25, 30));

    // Font text fields
    private final TextField controlsFontField = textField(20);
    private final TextField menuFontField = textField(20);
    private final TextField dialogFontField = textField(20);
    // Colors
    private final ColorPicker fieldNameColorPicker = new ColorPicker(settings().getColor(ColorName.FIELD_NAME));
    private final ColorPicker fieldValueColorPicker = new ColorPicker(settings().getColor(ColorName.FIELD_VALUE));
    private final ColorPicker actionAddColorPicker = new ColorPicker(settings().getColor(ColorName.ACTION_ADD));
    private final ColorPicker actionReplaceColorPicker = new ColorPicker(settings().getColor(ColorName.ACTION_REPLACE));
    private final ColorPicker actionDeleteColorPicker = new ColorPicker(settings().getColor(ColorName.ACTION_DELETE));
    private final ColorPicker actionRestoreColorPicker = new ColorPicker(settings().getColor(ColorName.ACTION_RESTORE));

    private final Map<FieldType, GeneratorOptions> passwordOptionsCopy = new EnumMap<>(FieldType.class);

    public SettingsDialog(Controller owner) {
        super(owner, settings().getDialogCssFileUrl());
        setTitle(UI_BUNDLE.get(I18N.OPTIONS));

        controlsFontField.setEditable(false);
        menuFontField.setEditable(false);
        dialogFontField.setEditable(false);

        loadFont(FontName.CONTROLS_FONT, controlsFontField);
        loadFont(FontName.MENU_FONT, menuFontField);
        loadFont(FontName.DIALOG_FONT, dialogFontField);

        createDefaultButtons(UI_BUNDLE, new ValidationSupport().invalidProperty());

        makePasswordOptionsLocalCopy();

        lengthComboBox.getItems().addAll(4, 6, 8, 16, 24, 32);
        typeComboBox.setItems(observableArrayList(settings().getPasswordFieldTypes()));
        typeComboBox.getSelectionModel().selectedItemProperty().addListener(
                (_, _, newValue) -> updatePasswordControls(newValue));
        typeComboBox.getSelectionModel().selectFirst();

        EventHandler<ActionEvent> updatePasswordOptionsCopy = _ -> onUpdatePasswordOptions();
        upperCaseCheckBox.setOnAction(updatePasswordOptionsCopy);
        lowerCaseCheckBox.setOnAction(updatePasswordOptionsCopy);
        digitsCheckBox.setOnAction(updatePasswordOptionsCopy);
        symbolsCheckBox.setOnAction(updatePasswordOptionsCopy);
        lengthComboBox.setOnAction(updatePasswordOptionsCopy);

        clearClipboardSecondsBox.getSelectionModel().select((Integer) settings().getClearClipboardSeconds());
        clearNotMaskedValuesCheckBox.setSelected(settings().getClearClipboardForUnmasked());

        var vBox = vBox(BIG_SPACING,
                hBox(SMALL_SPACING, typeComboBox),
                hBox(SMALL_SPACING, upperCaseCheckBox, lowerCaseCheckBox, digitsCheckBox, symbolsCheckBox),
                hBox(SMALL_SPACING, label(UI_BUNDLE.get(I18N.LENGTH, COLON)), lengthComboBox)
        );
        vBox.setPadding(new Insets(BIG_SPACING, 0, BIG_SPACING, 0));

        getDialogPane().setContent(
                new TabPane(
                        tab(UI_BUNDLE.get(I18N.SECURITY),
                                vBox(10,
                                        titledPane(UI_BUNDLE.get(I18N.CLIPBOARD),
                                                gridPane(List.of(
                                                        gridRow(
                                                                label(UI_BUNDLE.get(I18N.CLEAR_IN)),
                                                                clearClipboardSecondsBox,
                                                                label(UI_BUNDLE.get(I18N.SEC))
                                                        ),
                                                        gridRow(gridCell(clearNotMaskedValuesCheckBox, 3, 1))
                                                ), null, List.of(STYLE_GRID_PANE))
                                        )
                                )
                        ),
                        tab(UI_BUNDLE.get(I18N.PASSWORDS), vBox),
                        tab(UI_BUNDLE.get(I18N.FONTS),
                                vBox(10,
                                        titledPane(UI_BUNDLE.get(I18N.CONTROLS),
                                                gridPane(List.of(
                                                        gridRow(label(UI_BUNDLE.get(I18N.TEXT, COLON)),
                                                                controlsFontField,
                                                                button(ELLIPSIS,
                                                                        _ -> onFontSelected(controlsFontField))),
                                                        gridRow(label(UI_BUNDLE.get(I18N.MENU, COLON)),
                                                                menuFontField,
                                                                button(ELLIPSIS,
                                                                        _ -> onFontSelected(menuFontField)))
                                                ), null, List.of(STYLE_GRID_PANE))
                                        ),
                                        titledPane(UI_BUNDLE.get(I18N.DIALOGS),
                                                gridPane(List.of(
                                                        gridRow(dialogFontField,
                                                                button(ELLIPSIS,
                                                                        _ -> onFontSelected(dialogFontField)))
                                                ), null, List.of(STYLE_GRID_PANE))
                                        )
                                )
                        ),
                        tab(UI_BUNDLE.get(I18N.COLORS),
                                gridPane(List.of(
                                        gridRow(label(UI_BUNDLE.get(I18N.FIELD_NAME, COLON)),
                                                fieldNameColorPicker),
                                        gridRow(label(UI_BUNDLE.get(I18N.FIELD_VALUE, COLON)),
                                                fieldValueColorPicker),
                                        gridRow(SKIP, label(UI_BUNDLE.get(I18N.IMPORT))),
                                        gridRow(label(string(ImportAction.ADD.toString(), COLON)),
                                                actionAddColorPicker),
                                        gridRow(label(string(ImportAction.REPLACE.toString(), COLON)),
                                                actionReplaceColorPicker),
                                        gridRow(label(string(ImportAction.DELETE.toString(), COLON)),
                                                actionDeleteColorPicker),
                                        gridRow(label(string(ImportAction.RESTORE.toString(), COLON)),
                                                actionRestoreColorPicker)
                                ), null, List.of(STYLE_GRID_PANE))
                        )
                )
        );

        setResultConverter(buttonType -> {
            if (OK.equals(buttonType)) {
                settings().update(settings -> {
                    // Fonts
                    settings.setFont(FontName.CONTROLS_FONT, (Font) controlsFontField.getUserData());
                    settings.setFont(FontName.MENU_FONT, (Font) menuFontField.getUserData());
                    settings.setFont(FontName.DIALOG_FONT, (Font) dialogFontField.getUserData());

                    // Colors
                    settings.setColor(ColorName.FIELD_NAME, fieldNameColorPicker.getValue());
                    settings.setColor(ColorName.FIELD_VALUE, fieldValueColorPicker.getValue());
                    settings.setColor(ColorName.ACTION_ADD, actionAddColorPicker.getValue());
                    settings.setColor(ColorName.ACTION_REPLACE, actionReplaceColorPicker.getValue());
                    settings.setColor(ColorName.ACTION_DELETE, actionDeleteColorPicker.getValue());
                    settings.setColor(ColorName.ACTION_RESTORE, actionRestoreColorPicker.getValue());

                    settings.setPasswordOptions(passwordOptionsCopy);
                    settings.setClearClipboardSeconds(clearClipboardSecondsBox.getValue());

                    // Clipboard
                    settings.setClearClipboardForUnmasked(clearNotMaskedValuesCheckBox.isSelected());
                });

                settings().generateCssFiles();
                settings().reloadCssFile();
            }
            return buttonType;
        });
    }

    private void updatePasswordControls(FieldType type) {
        var options = passwordOptionsCopy.get(type);
        if (options == null) {
            throw new IllegalArgumentException(type.toString());
        }

        upperCaseCheckBox.setSelected(options.upperCase());
        lowerCaseCheckBox.setSelected(options.lowerCase());
        digitsCheckBox.setSelected(options.digits());
        symbolsCheckBox.setSelected(options.symbols());
        lengthComboBox.getSelectionModel().select((Integer) options.length());
    }

    private void makePasswordOptionsLocalCopy() {
        for (var type : FieldType.values()) {
            settings().getPasswordOptions(type).ifPresent(
                    options -> passwordOptionsCopy.put(type, options)
            );
        }
    }

    private void onUpdatePasswordOptions() {
        var type = typeComboBox.getSelectionModel().getSelectedItem();
        if (type == null) {
            throw new IllegalStateException("Field type must be selected");
        }
        passwordOptionsCopy.put(type, buildOptions());
    }

    private GeneratorOptions buildOptions() {
        return new GeneratorOptions(
                upperCaseCheckBox.isSelected(),
                lowerCaseCheckBox.isSelected(),
                digitsCheckBox.isSelected(),
                symbolsCheckBox.isSelected(),
                lengthComboBox.getSelectionModel().getSelectedItem()
        );
    }

    private void onFontSelected(TextField field) {
        var font = (Font) field.getUserData();
        new FontSelectorDialog(font)
                .showAndWait()
                .ifPresent(newFont -> setupFontField(field, newFont));
    }

    private void loadFont(FontName option, TextField field) {
        setupFontField(field, settings().getFont(option));
    }

    private void setupFontField(TextField field, Font font) {
        field.setUserData(font);
        field.setText(String.format("%s %s, %d",
                font.getFamily(), font.getStyle(), (int) font.getSize()));
    }
}
