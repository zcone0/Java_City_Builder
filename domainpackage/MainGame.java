package domainpackage;

import domainpackage.view.MainScreen;
import domainpackage.view.MainMenuScreen;
import domainpackage.view.MenuOverlay;
import domainpackage.model.persistence.SaveGame;
import domainpackage.model.persistence.LoadGame;
import domainpackage.model.persistence.SaveData;
import domainpackage.model.engine.MapGenerator;
import domainpackage.controller.GridController;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.animation.PauseTransition;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.effect.GaussianBlur;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.net.URL;

public class MainGame extends Application {
    private MainScreen mainScreen;
    private StackPane gameContainer;
    private MainMenuScreen mainMenuScreen;
    private MenuOverlay menuOverlay;
    private boolean nerdOptionsEnabled;
    private boolean use24HourTime;
    
    
    @Override
    public void start(Stage primaryStage) {
        mainScreen = new MainScreen();
        gameContainer = new StackPane(mainScreen);
        menuOverlay = new MenuOverlay(gameContainer);
        gameContainer.getChildren().add(menuOverlay);
        menuOverlay.setHideAction(() -> {
            mainScreen.setPauseMenuVisible(false);
            mainScreen.setEffect(null);
        });
        menuOverlay.setNerdOptionsAction(enabled -> {
            nerdOptionsEnabled = enabled;
            mainScreen.setNerdOptionsEnabled(enabled);
        });
        menuOverlay.setTimeFormatAction(enabled -> {
            use24HourTime = enabled;
            mainScreen.set24HourTimeEnabled(enabled);
        });


        LoadGame loadGame = new LoadGame();
        menuOverlay.setSaveExistsAction(loadGame::hasSave);
        menuOverlay.setLoadAction(slot -> loadSlot(loadGame, slot));

        // New SaveGame each time so it always sees the current mainScreen
        menuOverlay.setSaveAction(slot -> {
            System.out.println("Saving in slot " + slot);
            new SaveGame(mainScreen).saveAll(slot);
        });

        mainMenuScreen = new MainMenuScreen();
        mainMenuScreen.setSaveExistsAction(loadGame::hasSave);
        StackPane appRoot = new StackPane(mainMenuScreen, gameContainer);
        gameContainer.setVisible(false);

        mainMenuScreen.setStartAction(() -> {
            startNewGame();
        });

        mainMenuScreen.setLoadAction(slot -> {
            System.out.println("Loading from slot " + slot);
            loadSlot(loadGame, slot);
        });

        menuOverlay.setMainMenuAction(() -> {
            menuOverlay.hide();
            mainScreen.stopClock();
            mainScreen.setEffect(null);
            gameContainer.setVisible(false);
            mainMenuScreen.setVisible(true);
        });

        Scene scene = new Scene(appRoot, 960, 720);
        URL stylesheetResource = MainGame.class.getResource("/assets/ui/styles.css");
        if (stylesheetResource == null) {
            // BlueJ uses the project directory as the classpath, unlike Maven.
            stylesheetResource = MainGame.class.getResource("/resources/assets/ui/styles.css");
        }
        if (stylesheetResource == null) {
            throw new IllegalStateException("Could not find resources/assets/ui/styles.css");
        }
        scene.getStylesheets().add(stylesheetResource.toExternalForm());

        primaryStage.setTitle("EquiCity");
        primaryStage.setMinWidth(960);
        primaryStage.setMinHeight(720);
        primaryStage.setScene(scene);
        primaryStage.setMaximized(true);
        primaryStage.show();

        if (getParameters().getRaw().contains("--smoke-test")) {
            if (!primaryStage.isShowing()) {
                throw new IllegalStateException("The EquiCity window did not open.");
            }
            PauseTransition smokeTestDelay = new PauseTransition(Duration.seconds(2));
            smokeTestDelay.setOnFinished(event -> Platform.exit());
            smokeTestDelay.play();
        }

        scene.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ESCAPE) {
                event.consume();
                if (!gameContainer.isVisible()) {
                    return;
                }
                if (menuOverlay.isShowing()) {
                    if (menuOverlay.isPauseVisible()) {
                        menuOverlay.hide();
                        mainScreen.setEffect(null);
                    } else {
                        menuOverlay.showPause();
                    }
                } else if (mainScreen.cancelBuildingSelection()) {
                    return;
                } else if (mainScreen.dismissTutorial()) {
                    return;
                } else {
                    mainScreen.setPauseMenuVisible(true);
                    menuOverlay.showPause();
                    mainScreen.setEffect(new GaussianBlur(5));
                }
            }
        });

        appRoot.requestFocus();
    }
    
    private void startGameFrom(SaveData data){
        if (menuOverlay != null) {
            menuOverlay.hide();
        }
        if (mainScreen != null) {
            mainScreen.stopClock();
        }
        MapGenerator gen = new MapGenerator(data.seed(), data.chunksWide(), data.chunksHigh());
        mainScreen = new MainScreen(gen, data.grid(), data.money(), data.elapsedGameMinutes(),
                data.zoneStartMinutes());
        mainScreen.setNerdOptionsEnabled(nerdOptionsEnabled);
        mainScreen.set24HourTimeEnabled(use24HourTime);
        gameContainer.getChildren().set(0, mainScreen);
        mainMenuScreen.setVisible(false);
        gameContainer.setVisible(true);
        mainScreen.startClock();
        mainScreen.requestFocus();
    }

    private void startNewGame() {
        if (mainScreen != null) {
            mainScreen.stopClock();
        }
        mainScreen = new MainScreen();
        mainScreen.setNerdOptionsEnabled(nerdOptionsEnabled);
        mainScreen.set24HourTimeEnabled(use24HourTime);
        gameContainer.getChildren().set(0, mainScreen);
        menuOverlay.hide();
        mainScreen.setEffect(null);
        mainMenuScreen.setVisible(false);
        gameContainer.setVisible(true);
        mainScreen.startClock();
        mainScreen.startTutorial();
        mainScreen.requestFocus();
    }

    private void loadSlot(LoadGame loadGame, int slot) {
        loadGame.load(slot).ifPresentOrElse(
                this::startGameFrom,
                () -> {
                    Alert alert = new Alert(Alert.AlertType.WARNING);
                    alert.setTitle("Load Game");
                    alert.setHeaderText("Unable to load Save Slot " + slot);
                    alert.setContentText("The slot is empty or its save data could not be read.");
                    alert.showAndWait();
                });
    }

    public static void main(String[] args) {
        launch(args);
    }
}
