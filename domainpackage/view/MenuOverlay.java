package domainpackage.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.function.IntConsumer;
import java.util.function.Consumer;
import java.util.function.IntPredicate;

public class MenuOverlay extends StackPane {
    private Runnable mainMenuAction;
    private Runnable hideAction;
    private boolean pauseVisible;
    
    private IntConsumer saveAction;
    private IntConsumer loadAction;
    private IntPredicate saveExistsAction = slot -> false;
    private Consumer<Boolean> nerdOptionsAction;
    private Consumer<Boolean> timeFormatAction;
    private boolean nerdOptionsEnabled;
    private boolean use24HourTime;

    public MenuOverlay(Pane background) {
        getStyleClass().add("menu-overlay");
        setVisible(false);
        setAlignment(Pos.CENTER);
        setPickOnBounds(true);
    }
    
    public void setSaveAction(IntConsumer action) {
        saveAction = action;
    }

    public void setLoadAction(IntConsumer action) {
        loadAction = action;
    }

    public void setSaveExistsAction(IntPredicate action) {
        saveExistsAction = action;
    }

    public void setMainMenuAction(Runnable action) {
        mainMenuAction = action;
    }

    public void setHideAction(Runnable action) {
        hideAction = action;
    }

    public void setNerdOptionsAction(Consumer<Boolean> action) {
        nerdOptionsAction = action;
    }

    public void setTimeFormatAction(Consumer<Boolean> action) {
        timeFormatAction = action;
    }

    public boolean isNerdOptionsEnabled() {
        return nerdOptionsEnabled;
    }

    public boolean isShowing() {
        return isVisible();
    }

    public boolean isPauseVisible() {
        return pauseVisible;
    }

    public void showPause() {
        pauseVisible = true;
        VBox panel = createPanel("Pause");
        panel.getStyleClass().add("pause-panel");
        panel.getChildren().addAll(
                createOverlayButton("Resume", this::hide),
                createOverlayButton("Settings", this::showSettings),
                createOverlayButton("Save", this::showSaves),
                createOverlayButton("Main Menu", () -> {
                    if (mainMenuAction != null) {
                        mainMenuAction.run();
                    }
                }));
        show(panel);
    }

    public void showSettings() {
        pauseVisible = false;
        VBox panel = createPanel("Settings");
        panel.getStyleClass().add("settings-panel");
        panel.setMinSize(340, 300);
        panel.setPrefSize(340, 300);
        panel.setMaxSize(340, 300);
        CheckBox nerdOptions = new CheckBox("Nerd Options");
        nerdOptions.getStyleClass().add("settings-checkbox");
        nerdOptions.setSelected(nerdOptionsEnabled);
        nerdOptions.selectedProperty().addListener((observable, oldValue, enabled) -> {
            nerdOptionsEnabled = enabled;
            if (nerdOptionsAction != null) {
                nerdOptionsAction.accept(enabled);
            }
        });
        CheckBox twentyFourHourTime = new CheckBox("Use 24-hour time");
        twentyFourHourTime.getStyleClass().add("settings-checkbox");
        twentyFourHourTime.setSelected(use24HourTime);
        twentyFourHourTime.selectedProperty().addListener((observable, oldValue, enabled) -> {
            use24HourTime = enabled;
            if (timeFormatAction != null) {
                timeFormatAction.accept(enabled);
            }
        });
        panel.getChildren().addAll(
                nerdOptions,
                twentyFourHourTime,
                createOverlayButton("Back", this::showPause));
        show(panel);
    }

    // TODO: allow players to add a save title for each save
    public void showSaves() {
        pauseVisible = false;
        VBox panel = createPanel("Save");
        panel.getStyleClass().add("saves-panel");
        panel.setMinWidth(760);
        panel.setPrefWidth(860);
        panel.setMaxWidth(860);
        panel.setPrefHeight(230);
        panel.setMaxHeight(230);
        HBox slots = new HBox(10);
        slots.getStyleClass().add("save-slots");
        slots.setPrefWidth(800);
        slots.setMaxWidth(800);

        for (int slot = 1; slot <= 5; slot++) {
            final int slotNumber = slot;
            boolean hasSave = saveExistsAction.test(slotNumber);

            VBox slotCard = new VBox(8);
            slotCard.getStyleClass().add("save-slot-card");
            slotCard.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(slotCard, Priority.ALWAYS);

            Label slotLabel = new Label("Save Slot " + slot);
            slotLabel.getStyleClass().add("save-slot-label");
            slotLabel.setWrapText(true);
            slotCard.getChildren().add(slotLabel);

            if (hasSave) {
                Button loadButton = new Button("Load");
                loadButton.getStyleClass().add("save-slot-button");
                loadButton.setMaxWidth(Double.MAX_VALUE);
                loadButton.setOnAction(event -> {
                    if (loadAction != null) {
                        loadAction.accept(slotNumber);
                    }
                });
                slotCard.getChildren().add(loadButton);
            }

            Button saveButton = new Button("Save");
            saveButton.getStyleClass().add("save-slot-button");
            saveButton.setMaxWidth(Double.MAX_VALUE);
            saveButton.setOnAction(event -> {
                if (saveAction != null) {
                    saveAction.accept(slotNumber);
                    showSaves();
                }
            });
            slotCard.getChildren().add(saveButton);
            slots.getChildren().add(slotCard);
        }

        panel.getChildren().add(slots);
        show(panel);
    }

    public void hide() {
        pauseVisible = false;
        setVisible(false);
        getChildren().clear();
        if (hideAction != null) {
            hideAction.run();
        }
    }

    private VBox createPanel(String title) {
        Label heading = new Label(title);
        heading.getStyleClass().add("overlay-heading");

        VBox panel = new VBox(12);
        panel.getStyleClass().add("overlay-panel");
        panel.setAlignment(Pos.TOP_CENTER);
        panel.setPrefWidth(340);
        panel.setMaxWidth(340);
        panel.setPadding(new Insets(24));
        panel.getChildren().add(heading);
        return panel;
    }

    private Button createOverlayButton(String text, Runnable action) {
        Button button = new Button(text);
        button.getStyleClass().add("overlay-button");
        button.setMaxWidth(Double.MAX_VALUE);
        button.setOnAction(event -> action.run());
        return button;
    }

    private void show(VBox panel) {
        getChildren().clear();
        Pane backdrop = new Pane();
        backdrop.getStyleClass().add("overlay-backdrop");
        StackPane.setAlignment(panel, Pos.CENTER);
        getChildren().addAll(backdrop, panel);
        setVisible(true);
    }
}
