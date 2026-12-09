package domainpackage.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.application.Platform;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.GaussianBlur;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import java.util.function.IntConsumer;
import javafx.scene.layout.Pane;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntPredicate;

public class MainMenuScreen extends StackPane {
    private final Button startButton = new Button("Start");
    private final Button loadButton = new Button("Load");
    
    private IntConsumer loadAction;
    private IntPredicate saveExistsAction = slot -> false;
    private final List<Button> saveSlotButtons = new ArrayList<>();
    
    private Node createTitleImage() {
        URL titleResource = MainMenuScreen.class.getResource("/assets/Menu_Title.png");
        if (titleResource == null) {
            titleResource = MainMenuScreen.class.getResource("/resources/assets/Menu_Title.png");
        }
        if (titleResource == null) {
            System.err.println("Menu title image not found; displaying text title instead.");
            return createTextTitle();
        }
        try {
            Image titleImage = new Image(titleResource.toExternalForm());
            if (titleImage.isError()) {
                System.err.println("Unable to load menu title image: " + titleImage.getException());
                return createTextTitle();
            }

            ImageView titleImageView = new ImageView(titleImage);
            titleImageView.setFitWidth(800);
            titleImageView.setPreserveRatio(true);
            return titleImageView;
        } catch (IllegalStateException | IllegalArgumentException exception) {
            System.err.println("Unable to create menu title image: " + exception.getMessage());
            return createTextTitle();
        }
    }

    private Label createTextTitle() {
        Label title = new Label("EquiCity");
        title.getStyleClass().add("main-menu-title");
        return title;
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
    
    public MainMenuScreen() {
        final Button quitButton = new Button("Quit");
        getStyleClass().add("main-menu-screen");
        startButton.getStyleClass().add("main-menu-button");
        loadButton.getStyleClass().add("main-menu-button");
        quitButton.getStyleClass().add("main-menu-button");
        startButton.setMaxWidth(Double.MAX_VALUE);
        loadButton.setMaxWidth(Double.MAX_VALUE);
        quitButton.setMaxWidth(Double.MAX_VALUE);
        quitButton.setOnAction(event -> Platform.exit());
        
        VBox panel = createPanel("Load Game");
        panel.getStyleClass().add("saves-panel");
        VBox slots = new VBox(8);
        slots.getStyleClass().add("save-slots");
        Button back = new Button("Back");
        back.getStyleClass().add("overlay-button");
        back.setMaxWidth(Double.MAX_VALUE);
        VBox menuBox = new VBox(10, startButton, loadButton, quitButton);
        menuBox.getStyleClass().add("main-menu-box");
        menuBox.setAlignment(Pos.CENTER);

        VBox menuContent = new VBox(18, createTitleImage(), menuBox);
        menuContent.getStyleClass().add("main-menu-content");
        menuContent.setAlignment(Pos.CENTER);

        for (int slot = 1; slot <= 5; slot++) {
            final int slotNumber = slot;
            
            HBox row = new HBox();
            row.getStyleClass().add("save-slot-row");

            Label slotLabel = new Label("Save Slot " + slot);
            slotLabel.getStyleClass().add("save-slot-label");
            HBox.setHgrow(slotLabel, Priority.ALWAYS);

            Button slotButton = new Button("Empty");
            slotButton.getStyleClass().add("save-slot-button");
            slotButton.setDisable(true);
            slotButton.setOnAction(event -> {
                if (loadAction != null) {
                    loadAction.accept(slotNumber);
                }
            });
            saveSlotButtons.add(slotButton);
            row.getChildren().addAll(slotLabel, slotButton);
            slots.getChildren().add(row);
        }

        back.setOnAction(event -> {
            getChildren().clear();
            setAlignment(Pos.CENTER);
            getChildren().addAll(createBackground(), createDarkeningLayer(), menuContent);
        });
        panel.getChildren().addAll(back, slots);

        loadButton.setOnAction(event -> {
            refreshSaveSlots();
            show(panel);
        });

        setAlignment(Pos.CENTER);
        getChildren().addAll(createBackground(), createDarkeningLayer(), menuContent);
    }
    private void show(VBox panel) {
        getChildren().clear();
        Pane backdrop = new Pane();
        backdrop.getStyleClass().add("overlay-backdrop");
        getChildren().addAll(backdrop, panel);
        setVisible(true);
    }

    public void setStartAction(Runnable action) {
        startButton.setOnAction(event -> action.run());
    }
    public void setLoadAction(IntConsumer action){
        loadAction = action;
    }

    public void setSaveExistsAction(IntPredicate action) {
        saveExistsAction = action;
    }

    private void refreshSaveSlots() {
        for (int index = 0; index < saveSlotButtons.size(); index++) {
            boolean hasSave = saveExistsAction.test(index + 1);
            Button slotButton = saveSlotButtons.get(index);
            slotButton.setText(hasSave ? "Load" : "Empty");
            slotButton.setDisable(!hasSave);
        }
    }

    private Node createBackground() {
        URL backgroundResource = MainMenuScreen.class.getResource("/assets/background.png");
        if (backgroundResource == null) {
            backgroundResource = MainMenuScreen.class.getResource("/resources/assets/background.png");
        }
        if (backgroundResource == null) {
            return new Region();
        }

        ImageView background = new ImageView(new Image(backgroundResource.toExternalForm()));
        background.setPreserveRatio(false);
        background.fitWidthProperty().bind(widthProperty());
        background.fitHeightProperty().bind(heightProperty());
        background.setEffect(new GaussianBlur(4));
        return background;
    }

    private Region createDarkeningLayer() {
        Region darkeningLayer = new Region();
        darkeningLayer.getStyleClass().add("main-menu-darkening");
        return darkeningLayer;
    }
}
