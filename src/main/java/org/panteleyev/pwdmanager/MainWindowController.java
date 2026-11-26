// Copyright (c) Petr Panteleyev
// SPDX-License-Identifier: MIT
package org.panteleyev.pwdmanager;

import javafx.application.Platform;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Control;
import javafx.scene.control.ListView;
import javafx.scene.control.MenuBar;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.control.SplitPane;
import javafx.scene.control.TextField;
import javafx.scene.control.TitledPane;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;
import org.controlsfx.control.textfield.TextFields;
import org.panteleyev.freedesktop.Utility;
import org.panteleyev.freedesktop.entry.DesktopEntryBuilder;
import org.panteleyev.freedesktop.entry.DesktopEntryType;
import org.panteleyev.freedesktop.menu.Category;
import org.panteleyev.fx.Controller;
import org.panteleyev.fx.FxAction;
import org.panteleyev.pwdmanager.bundles.I18N;
import org.panteleyev.pwdmanager.cells.RecordListCell;
import org.panteleyev.pwdmanager.dialogs.AboutDialog;
import org.panteleyev.pwdmanager.dialogs.CardDialog;
import org.panteleyev.pwdmanager.dialogs.EditCardDialog;
import org.panteleyev.pwdmanager.dialogs.EditNoteDialog;
import org.panteleyev.pwdmanager.dialogs.NoteDialog;
import org.panteleyev.pwdmanager.dialogs.PasswordDialog;
import org.panteleyev.pwdmanager.imprt.ImportDialog;
import org.panteleyev.pwdmanager.model.Card;
import org.panteleyev.pwdmanager.model.Note;
import org.panteleyev.pwdmanager.model.RecordType;
import org.panteleyev.pwdmanager.model.WalletRecord;
import org.panteleyev.pwdmanager.service.ClipboardService;
import org.panteleyev.pwdmanager.service.FileService;
import org.panteleyev.pwdmanager.service.FileServiceException;
import org.panteleyev.pwdmanager.service.SearchService;
import org.panteleyev.pwdmanager.settings.SettingsDialog;

import java.io.File;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;

import static java.util.Objects.requireNonNull;
import static org.panteleyev.freedesktop.Utility.isLinux;
import static org.panteleyev.freedesktop.entry.DesktopEntryBuilder.localeString;
import static org.panteleyev.fx.FxAction.fxAction;
import static org.panteleyev.fx.factories.FileChooserFactory.fileChooser;
import static org.panteleyev.fx.factories.MenuFactory.checkMenuItem;
import static org.panteleyev.fx.factories.MenuFactory.menu;
import static org.panteleyev.fx.factories.MenuFactory.menuBar;
import static org.panteleyev.fx.factories.MenuFactory.menuItem;
import static org.panteleyev.fx.factories.StringFactory.ELLIPSIS;
import static org.panteleyev.fx.factories.TextFieldFactory.searchField;
import static org.panteleyev.pwdmanager.Constants.APP_TITLE;
import static org.panteleyev.pwdmanager.Constants.EXTENSION_FILTER;
import static org.panteleyev.pwdmanager.Constants.UI_BUNDLE;
import static org.panteleyev.pwdmanager.Shortcuts.SHIFT_DELETE;
import static org.panteleyev.pwdmanager.Shortcuts.SHORTCUT_ALT_S;
import static org.panteleyev.pwdmanager.Shortcuts.SHORTCUT_C;
import static org.panteleyev.pwdmanager.Shortcuts.SHORTCUT_E;
import static org.panteleyev.pwdmanager.Shortcuts.SHORTCUT_F;
import static org.panteleyev.pwdmanager.Shortcuts.SHORTCUT_I;
import static org.panteleyev.pwdmanager.Shortcuts.SHORTCUT_N;
import static org.panteleyev.pwdmanager.Shortcuts.SHORTCUT_O;
import static org.panteleyev.pwdmanager.Shortcuts.SHORTCUT_T;
import static org.panteleyev.pwdmanager.Shortcuts.SHORTCUT_V;
import static org.panteleyev.pwdmanager.imprt.ImportUtil.calculateImport;
import static org.panteleyev.pwdmanager.settings.Settings.settings;

public final class MainWindowController extends Controller {
    private static final Logger LOGGER = Logger.getLogger(MainWindowController.class.getName());
    private final SimpleObjectProperty<File> currentFile = new SimpleObjectProperty<>();
    private final ObservableList<WalletRecord> recordList = FXCollections.observableArrayList();

    private final SearchService searchService = new SearchService(recordList);
    private final ListView<WalletRecord> cardListView = new ListView<>(searchService.getFilteredList());
    private final BorderPane leftPane = new BorderPane(cardListView);
    private final TitledPane treeViewPane = new TitledPane("", leftPane);
    private final TextField searchTextField =
            searchField(TextFields::createClearableTextField, searchService::doSearch);
    private final BorderPane recordViewPane = new BorderPane();

    private final CardViewer cardContentView = new CardViewer();
    private final FileService fileService = new FileService();
    private final ClipboardService clipboardService = new ClipboardService();
    private String currentPassword;

    // Actions
    private final FxAction newCardAction = fxAction(UI_BUNDLE.get(I18N.NEW_CARD, ELLIPSIS))
            .onAction(_ -> onNewCard())
            .accelerator(SHORTCUT_N);
    private final FxAction newNoteAction = fxAction(UI_BUNDLE.get(I18N.NEW_NOTE, ELLIPSIS))
            .onAction(_ -> onNewNote())
            .accelerator(SHORTCUT_T);
    private final FxAction editCardAction = fxAction(UI_BUNDLE.get(I18N.EDIT_BUTTON, ELLIPSIS))
            .onAction(_ -> onEditCard())
            .accelerator(SHORTCUT_E)
            .disable(true);
    private final FxAction deleteCardAction = fxAction(UI_BUNDLE.get(I18N.DELETE))
            .onAction(_ -> onDeleteRecord())
            .accelerator(SHIFT_DELETE)
            .disable(true);
    private final FxAction restoreCardAction = fxAction(UI_BUNDLE.get(I18N.RESTORE))
            .onAction(_ -> onRestoreRecord())
            .visible(false);
    private final FxAction favoriteAction = fxAction(UI_BUNDLE.get(I18N.FAVORITE))
            .onAction(_ -> onFavorite())
            .accelerator(SHORTCUT_I)
            .disable(true)
            .selected(false);
    private final FxAction pasteAction = fxAction(UI_BUNDLE.get(I18N.PASTE))
            .onAction(_ -> onCardPaste())
            .accelerator(SHORTCUT_V)
            .disable(true);

    public MainWindowController(Stage stage, StartupParameters params) {
        super(stage, settings().getMainCssFilePath());

        setupActions();
        setupWindow(new BorderPane(createControls(), createMainMenu(), null, null, null));

        cardListView.getSelectionModel().selectedItemProperty().addListener(_ -> onListViewSelected());

        leftPane.setTop(searchTextField);
        BorderPane.setMargin(searchTextField, new Insets(0, 0, 10, 0));

        recordViewPane.setCenter(cardContentView);

        Platform.runLater(() -> {
            settings().loadStageDimensions(MainWindowController.this);
            cardListView.requestFocus();
        });

        if (params != null) {
            loadDocument(params.initialFile(), params.password(), params.saveFileName());
        }
    }

    @Override
    public String getTitle() {
        return APP_TITLE;
    }

    public static Alert newConfirmationAlert(String message) {
        var alert = new Alert(Alert.AlertType.CONFIRMATION, message, ButtonType.YES, ButtonType.NO);
        alert.setTitle(UI_BUNDLE.get(I18N.CONFIRMATION));
        alert.setHeaderText(UI_BUNDLE.get(I18N.CONFIRMATION));
        return alert;
    }

    private MenuBar createMainMenu() {
        // Edit
        var filterMenuItem = menuItem(UI_BUNDLE.get(I18N.FILTER), _ -> onFilter());
        filterMenuItem.setAccelerator(SHORTCUT_F);
        var copyMenuItem = menuItem(UI_BUNDLE.get(I18N.COPY), _ -> onCardCopy());
        copyMenuItem.setAccelerator(SHORTCUT_C);

        var editMenu = menu(
                UI_BUNDLE.get(I18N.EDIT),
                editCardAction.createMenuItem(),
                new SeparatorMenuItem(),
                newCardAction.createMenuItem(),
                newNoteAction.createMenuItem(),
                new SeparatorMenuItem(),
                filterMenuItem,
                new SeparatorMenuItem(),
                favoriteAction.createCheckMenuItem(),
                new SeparatorMenuItem(),
                copyMenuItem,
                pasteAction.createMenuItem(),
                new SeparatorMenuItem(),
                deleteCardAction.createMenuItem(),
                restoreCardAction.createMenuItem()
        );

        var showDeletedItemsMenuItem = checkMenuItem(UI_BUNDLE.get(I18N.SHOW_DELETED));
        showDeletedItemsMenuItem.setSelected(false);
        showDeletedItemsMenuItem.selectedProperty().bindBidirectional(searchService.showDeletedRecordsProperty());

        // File
        var newFileMenuItem = menuItem(UI_BUNDLE.get(I18N.NEW_FILE), _ -> onNewFile());
        var openFileMenuItem = menuItem(UI_BUNDLE.get(I18N.OPEN), _ -> onOpenFile());
        openFileMenuItem.setAccelerator(SHORTCUT_O);
        var exitMenuItem = menuItem(UI_BUNDLE.get(I18N.EXIT), _ -> onExit());
        // Tools
        var importMenuItem = menuItem(UI_BUNDLE.get(I18N.IMPORT, ELLIPSIS), _ -> onImportFile());
        importMenuItem.disableProperty().bind(currentFile.isNull());
        var exportMenuItem = menuItem(UI_BUNDLE.get(I18N.EXPORT, ELLIPSIS), _ -> onExportFile());
        exportMenuItem.disableProperty().bind(currentFile.isNull());
        var purgeMenuItem = menuItem(UI_BUNDLE.get(I18N.PURGE, ELLIPSIS), _ -> onPurge());
        purgeMenuItem.disableProperty().bind(currentFile.isNull());
        var changePasswordMenuItem = menuItem(UI_BUNDLE.get(I18N.CHANGE_PASSWORD, ELLIPSIS),
                _ -> onChangePassword());
        changePasswordMenuItem.disableProperty().bind(currentFile.isNull());
        var optionsMenuItem = menuItem(UI_BUNDLE.get(I18N.OPTIONS, ELLIPSIS), _ -> onOptions());
        optionsMenuItem.setAccelerator(SHORTCUT_ALT_S);
        var desktopEntryMenuItem = menuItem(UI_BUNDLE.get(I18N.CREATE_DESKTOP_ENTRY),
                _ -> onCreateDesktopEntry());
        // Help
        var aboutMenuItem = menuItem(UI_BUNDLE.get(I18N.HELP_ABOUT, ELLIPSIS), _ -> onAbout());

        var menuBar = menuBar(
                menu(UI_BUNDLE.get(I18N.FILE),
                        newFileMenuItem,
                        openFileMenuItem,
                        new SeparatorMenuItem(),
                        exitMenuItem),
                // Edit
                editMenu,
                menu(UI_BUNDLE.get(I18N.VIEW), showDeletedItemsMenuItem),
                // Tools
                menu(UI_BUNDLE.get(I18N.TOOLS),
                        importMenuItem,
                        exportMenuItem,
                        new SeparatorMenuItem(),
                        purgeMenuItem,
                        new SeparatorMenuItem(),
                        changePasswordMenuItem,
                        new SeparatorMenuItem(),
                        optionsMenuItem,
                        isLinux() ? new SeparatorMenuItem() : null,
                        isLinux() ? desktopEntryMenuItem : null
                ),
                // Help
                menu(UI_BUNDLE.get(I18N.HELP), aboutMenuItem)
        );
        menuBar.getMenus().forEach(menu -> menu.disableProperty().bind(getStage().focusedProperty().not()));

        return menuBar;
    }

    private void setupActions() {
        var binding = currentFile.isNull().or(searchTextField.textProperty().isEmpty().not());
        newCardAction.disableProperty().bind(binding);
        newNoteAction.disableProperty().bind(binding);
    }

    private Control createControls() {
        BorderPane.setAlignment(cardListView, Pos.CENTER);

        cardListView.setCellFactory(_ -> new RecordListCell());
        cardListView.setContextMenu(createContextMenu());

        treeViewPane.setMaxHeight(Double.MAX_VALUE);
        treeViewPane.setMaxWidth(Double.MAX_VALUE);

        var split = new SplitPane(treeViewPane, recordViewPane);
        split.setDividerPositions(0.30);

        return split;
    }

    private ContextMenu createContextMenu() {
        return new ContextMenu(
                editCardAction.createMenuItem(),
                new SeparatorMenuItem(),
                favoriteAction.createCheckMenuItem(),
                new SeparatorMenuItem(),
                newCardAction.createMenuItem(),
                newNoteAction.createMenuItem(),
                new SeparatorMenuItem(),
                deleteCardAction.createMenuItem(),
                restoreCardAction.createMenuItem(),
                new SeparatorMenuItem(),
                menuItem(UI_BUNDLE.get(I18N.COPY), _ -> onCardCopy()),
                pasteAction.createMenuItem()
        );
    }

    private Optional<WalletRecord> getSelectedItem() {
        return Optional.ofNullable(cardListView.getSelectionModel().getSelectedItem());
    }

    private void onExit() {
        if (currentFile.get() != null) {
            writeDocument();
        }
        getStage().fireEvent(new WindowEvent(getStage(), WindowEvent.WINDOW_CLOSE_REQUEST));
    }

    private void onImportFile() {
        var file = fileChooser(UI_BUNDLE.get(I18N.OPEN), List.of(EXTENSION_FILTER))
                .showOpenDialog(getStage());
        if (file == null || !file.exists()) return;

        new PasswordDialog(this, file, false).showAndWait().ifPresent(password -> {
            try {
                var list = fileService.loadDocument(file, password);

                var importRecords = calculateImport(recordList, list);
                if (importRecords.isEmpty()) {
                    new Alert(Alert.AlertType.INFORMATION, UI_BUNDLE.get(I18N.NOTHING_TO_IMPORT), ButtonType.OK)
                            .showAndWait();
                } else {
                    new ImportDialog(this, importRecords).showAndWait().ifPresent(records -> {
                        for (var r : records) {
                            if (r.existingCard() != null) {
                                recordList.removeAll(r.existingCard());
                            }
                            recordList.add(r.cardToImport());
                        }
                        if (!records.isEmpty()) {
                            writeDocument();
                        }
                    });
                }
            } catch (FileServiceException ex) {
                LOGGER.log(Level.SEVERE, "Exception while importing file " + file.getAbsolutePath(), ex);
                Platform.runLater(() -> {
                    var alert = new Alert(Alert.AlertType.ERROR);
                    alert.setTitle(UI_BUNDLE.get(I18N.ERROR));
                    alert.setHeaderText("Unable to import file");
                    alert.setContentText(ex.getUserMessage());
                    alert.showAndWait();
                });
            }
        });
    }

    private void onExportFile() {
        var file = fileChooser(UI_BUNDLE.get(I18N.SAVE), List.of(EXTENSION_FILTER))
                .showSaveDialog(getStage());
        if (file == null) return;

        new PasswordDialog(this, file, false)
                .showAndWait()
                .ifPresent(password -> writeDocument(file, password));
    }

    private void processNewRecord(WalletRecord newRecord) {
        recordList.add(newRecord);
        cardListView.getSelectionModel().select(newRecord);
        cardListView.scrollTo(newRecord);
        writeDocument();
    }

    private void onDeleteRecord() {
        getSelectedItem().ifPresent((WalletRecord item) -> {
            var messagePattern = UI_BUNDLE.get(item.active() ? I18N.SURE_TO_DELETE : I18N.SURE_TO_FINALLY_DELETE);

            newConfirmationAlert(String.format(messagePattern, item.name())).showAndWait()
                    .filter(x -> x.equals(ButtonType.YES))
                    .ifPresent(_ -> {
                        if (item.active()) {
                            var newCard = item.setActive(false);
                            updateListItem(newCard);
                            writeDocument();
                        } else {
                            recordList.remove(item);
                            writeDocument();
                        }
                    });
        });
    }

    private void onRestoreRecord() {
        getSelectedItem().ifPresent(card -> {
            var newCard = card.setActive(true);
            updateListItem(newCard);
            writeDocument();
        });
    }

    private void onNewCard() {
        new CardDialog(this, RecordType.PASSWORD)
                .showAndWait()
                .ifPresent(this::processNewRecord);
    }

    private void onNewNote() {
        new NoteDialog(this).showAndWait().ifPresent(this::processNewRecord);
    }

    private void onFilter() {
        searchTextField.requestFocus();
    }

    private void setupRecordViewer(WalletRecord record) {
        switch (record) {
            case Card card -> {
                var wrappers = card.fields().stream()
                        .filter(f -> !f.isEmpty())
                        .map(FieldWrapper::new)
                        .toList();
                cardContentView.setData(card, FXCollections.observableArrayList(wrappers));
            }
            case Note note -> cardContentView.setData(note);
            case null -> cardContentView.clearData();
        }
    }

    private void onListViewSelected() {
        var item = cardListView.getSelectionModel().getSelectedItem();

        if (item != null) {
            editCardAction.disable(!item.active());
            deleteCardAction.text(UI_BUNDLE.get(item.active() ? I18N.DELETE : I18N.DELETE_FINALLY))
                    .disable(false);
            restoreCardAction.visible(!item.active());
            favoriteAction.disable(false).selected(item.favorite());
        } else {
            editCardAction.disable(true);
            deleteCardAction.disable(true);
            restoreCardAction.visible(false);
            favoriteAction.disable(true).selected(false);
        }

        var pasteEnable = false;
        if (item != null && clipboardService.isClipboardHasRecord()) {
            var sourceId = clipboardService.getClipboardUuid();
            var sourceItem = findRecordById(sourceId);
            pasteEnable = sourceItem != null && sourceItem.isPresent();
        }
        pasteAction.disable(!pasteEnable);

        setupRecordViewer(item);
    }

    private Optional<WalletRecord> findByUuid(UUID uuid) {
        return recordList.stream().filter(x -> x.uuid().equals(uuid)).findFirst();
    }

    private void processEditedRecord(WalletRecord r) {
        var index = getIndexByUUID(r.uuid());
        if (index != -1) {
            recordList.set(index, r);
        }

        cardListView.scrollTo(r);
        cardListView.getSelectionModel().select(r);

        writeDocument();
    }

    private void onEditCard() {
        getSelectedItem().ifPresent(item -> {
            var dialog = switch (item) {
                case Card card -> new EditCardDialog(this, card);
                case Note note -> new EditNoteDialog(this, note);
            };
            dialog.showAndWait().ifPresent(this::processEditedRecord);
        });
    }

    private void onAbout() {
        new AboutDialog(this).showAndWait();
    }

    private void onCardCopy() {
        getSelectedItem().ifPresent(clipboardService::putRecordToClipboard);
    }

    private void onCardPaste() {
        var sourceId = clipboardService.getClipboardUuid();
        if (sourceId == null) {
            return;
        }

        findByUuid(sourceId).ifPresent(sourceRecord -> {
            var newRecord = sourceRecord.copyWithNewUuid();
            recordList.add(newRecord);
            cardListView.getSelectionModel().select(newRecord);
            cardListView.scrollTo(newRecord);
            writeDocument();
        });
    }

    private int getIndexByUUID(UUID uuid) {
        for (int index = 0; index < recordList.size(); index++) {
            if (recordList.get(index).uuid().equals(uuid)) {
                return index;
            }
        }
        return -1;
    }

    private void updateListItem(WalletRecord card) {
        var index = getIndexByUUID(card.uuid());
        if (index == -1) return;
        recordList.set(index, card);
    }

    private void onFavorite() {
        getSelectedItem().ifPresent(card -> {
            var newCard = card.setFavorite(!card.favorite());
            updateListItem(newCard);
            cardListView.getSelectionModel().select(newCard);
            cardListView.scrollTo(newCard);
            writeDocument();
        });
    }

    private Optional<WalletRecord> findRecordById(UUID uuid) {
        return searchService.getRecordList().stream().filter(x -> x.uuid().equals(uuid)).findFirst();
    }

    private void setTitle() {
        if (currentFile.get() == null) {
            getStage().setTitle(APP_TITLE);
        } else {
            getStage().setTitle(APP_TITLE + " -- " + currentFile.get().getAbsolutePath());
        }
    }

    private void onNewFile() {
        var file = fileChooser(UI_BUNDLE.get(I18N.NEW_FILE), List.of(EXTENSION_FILTER))
                .showSaveDialog(getStage());
        if (file != null) {
            new PasswordDialog(this, file, true).showAndWait().ifPresent(password -> {
                currentPassword = password;
                recordList.clear();

                currentFile.set(file);
                settings().setCurrentFile(currentFile.get().getAbsolutePath());

                setTitle();
                writeDocument();
            });
        }
    }

    private void onOpenFile() {
        var file = fileChooser(UI_BUNDLE.get(I18N.OPEN), List.of(EXTENSION_FILTER))
                .showOpenDialog(getStage());
        if (file != null) {
            loadDocument(file, true);
        }
    }

    private void loadDocument(File file, String password, boolean changeSettings) {
        currentPassword = password;

        try {
            var list = fileService.loadDocument(file, password);
            recordList.setAll(list);

            currentFile.set(file);
            if (changeSettings) {
                settings().setCurrentFile(currentFile.get().getAbsolutePath());
            }

            setTitle();
        } catch (FileServiceException ex) {
            var path = file.getAbsolutePath();
            var alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle(UI_BUNDLE.get(I18N.ERROR));
            alert.setHeaderText(UI_BUNDLE.get(I18N.UNABLE_TO_READ_FILE, ": ") + path);
            alert.setContentText(ex.getUserMessage());
            alert.showAndWait();
            LOGGER.log(Level.SEVERE, "Exception while reading file " + path, ex);
        }
    }

    private void loadDocument(File file, boolean changeSettings) {
        if (!file.exists()) {
            currentFile.set(null);
            if (changeSettings) {
                settings().setCurrentFile("");
            }
            setTitle();
        } else {
            new PasswordDialog(this, file, false).showAndWait()
                    .ifPresent(password -> loadDocument(file, password, changeSettings));
        }
    }

    private void writeDocument() {
        requireNonNull(currentFile.get());
        writeDocument(currentFile.get(), currentPassword);
    }

    private void writeDocument(File file, String password) {
        try {
            fileService.writeDocument(file, password, recordList);
        } catch (FileServiceException ex) {
            LOGGER.log(Level.SEVERE, "Exception while writing file " + file.getAbsolutePath(), ex);
            Platform.runLater(() -> {
                var alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle(UI_BUNDLE.get(I18N.ERROR));
                alert.setHeaderText("Unable to save file");
                alert.setContentText(ex.getUserMessage());
                alert.showAndWait();
            });
        }
    }

    private void onChangePassword() {
        new PasswordDialog(this, currentFile.get(), true).showAndWait().ifPresent(password -> {
            currentPassword = password;
            writeDocument();
        });
    }

    private void onOptions() {
        new SettingsDialog(this).showAndWait();
    }

    @Override
    protected void onWindowHiding() {
        super.onWindowHiding();
        settings().saveWindowsSettings();
    }

    private void onPurge() {
        newConfirmationAlert(UI_BUNDLE.get(I18N.SURE_TO_PURGE)).showAndWait()
                .filter(x -> x.equals(ButtonType.YES))
                .ifPresent(_ -> {
                    recordList.removeIf(card -> !card.active());
                    writeDocument();
                });
    }

    private void onCreateDesktopEntry() {
        if (!isLinux()) return;

        Utility.getExecutablePath().ifPresent(command -> {
            var execFile = new File(command);
            var rootDir = execFile.getParentFile().getParentFile().getAbsolutePath();

            var desktopEntry = new DesktopEntryBuilder(DesktopEntryType.APPLICATION)
                    .version(DesktopEntryBuilder.VERSION_1_5)
                    .name("Password Manager")
                    .name(localeString("Менеджер паролей", "ru_RU"))
                    .categories(List.of(Category.UTILITY, Category.JAVA))
                    .comment("Application to store passwords and other sensitive information")
                    .comment(localeString("Хранение паролей и другой секретной информации", "ru_RU"))
                    .exec("\"" + command + "\"")
                    .icon(rootDir + "/lib/Password Manager.png")
                    .build();
            desktopEntry.write("password-manager");
        });
    }
}
