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

public class MainMenuScreen extends StackPane {
    private final Button startButton = new Button("Start");
    private final Button loadButton = new Button("Load");
    
    private IntConsumer loadAction;
    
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

        for (int slot = 1; slot <= 5; slot++) {
            final int slotNumber = slot;
            
            HBox row = new HBox();
            row.getStyleClass().add("save-slot-row");

            Label slotLabel = new Label("Save Slot " + slot);
            slotLabel.getStyleClass().add("save-slot-label");
            HBox.setHgrow(slotLabel, Priority.ALWAYS);

            Button saveButton = new Button("Load");
            saveButton.getStyleClass().add("save-slot-button");
            saveButton.setOnAction(event -> {
                if (loadAction != null) {
                    loadAction.accept(slotNumber);
                }
            });
            row.getChildren().addAll(slotLabel, saveButton);
            slots.getChildren().add(row);
        }
        
        loadButton.setOnAction(event -> {
            panel.getChildren().add(slots);
            show(panel);
        });

        VBox menuBox = new VBox(10, startButton, loadButton, quitButton);
        menuBox.getStyleClass().add("main-menu-box");
        menuBox.setAlignment(Pos.CENTER);

        Label title = new Label("EquiCity");
        title.getStyleClass().add("main-menu-title");

        VBox menuContent = new VBox(18, title, menuBox);
        menuContent.getStyleClass().add("main-menu-content");
        menuContent.setAlignment(Pos.CENTER);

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
    
    // TODO: this was my attempt to create a panel that pops up after start button which displays:
    // Start a new game 
    // OR
    // select one of the 5 save slots to load
    private void startBox(){ 
        Label heading = new Label("START");
        heading.getStyleClass().add("overlay-heading");

        VBox panel = new VBox(12);
        panel.getStyleClass().add("overlay-panel");
        panel.setAlignment(Pos.TOP_CENTER);
        panel.setPrefWidth(340);
        panel.setMaxWidth(340);
        panel.setPadding(new Insets(24));
        panel.getChildren().add(heading);
        panel.getStyleClass().add("saves-panel");
        
        VBox slots = new VBox(8);
        slots.getStyleClass().add("save-slots");

        for (int slot = 1; slot <= 5; slot++) {
            final int slotNumber = slot;
            
            HBox row = new HBox();
            row.getStyleClass().add("save-slot-row");

            Label slotLabel = new Label("Save Slot " + slot);
            slotLabel.getStyleClass().add("save-slot-label");
            HBox.setHgrow(slotLabel, Priority.ALWAYS);

            Button saveButton = new Button("Save");
            saveButton.getStyleClass().add("save-slot-button");
            saveButton.setOnAction(event -> {
                if (loadAction != null) {
                    loadAction.accept(slotNumber);
                }
            });
            row.getChildren().addAll(slotLabel, saveButton);
            slots.getChildren().add(row);
        }

        panel.getChildren().add(slots);
        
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
