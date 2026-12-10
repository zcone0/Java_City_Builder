package domainpackage.view;

import java.util.List;
import java.util.*;

import javafx.geometry.Insets;
import javafx.geometry.Point2D;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Labeled;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.transform.Scale;
import javafx.scene.control.ComboBox;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.input.MouseButton;
import javafx.scene.input.ScrollEvent;
import javafx.scene.input.ZoomEvent;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import domainpackage.model.engine.Biome;
import domainpackage.model.engine.Chunk;
import domainpackage.model.engine.MapGenerator;
import domainpackage.model.engine.NoiseGenerator;
import domainpackage.model.engine.ZoneSimulation;
import domainpackage.model.structure.structureColors;

import domainpackage.controller.GridController;
import domainpackage.controller.Point;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.BiConsumer;

import javafx.application.Platform;
import javafx.animation.AnimationTimer;
import domainpackage.model.engine.GameClock;


public class MainScreen extends BorderPane {
    private static final int TILE_SIZE = 16;
    private static final double MAX_ZOOM = 3.0;
    private static final long MINUTES_PER_DAY = 24 * 60;
    public static final int STARTING_MONEY = 5000;

    private static final Map<Biome, Color> BIOME_COLORS = new EnumMap<>(Biome.class);

    static {
        for (Biome biome : Biome.values()) {
            BIOME_COLORS.put(
                    biome,
                    Color.rgb(
                            (biome.getDebugColorHex() >> 16) & 0xff,
                            (biome.getDebugColorHex() >> 8) & 0xff,
                            biome.getDebugColorHex() & 0xff
                    )
            );
        }
    }

    private static final List<String> BUILD_OPTIONS = List.of(
            "Road", "Store", "Park", "Power Plant", "Water Tower", "School",
            "Hospital", "Police Station", "Fire Station", "Transit Stop",
            "Library", "Stadium", "Demolish");

    private final Label selectedOption = new Label("Nothing selected");
    private final Label selectedCostLabel = new Label("Cost: --");
    private final Label selectedDescriptionLabel = new Label("Select an item to see what it does.");
    private final Label selectedEffectLabel = new Label();
    private final Label selectedCoverageLabel = new Label("Hover over a tile to inspect coverage.");
    private final Label statusLabel = new Label("Select a structure to build");
    private final Label moneyLabel = new Label();
    private final Label populationLabel = new Label();
    private final Label jobsLabel = new Label();
    private final Label nerdInfoLabel = new Label();
    private final Label timeLabel = new Label();
    private final VBox optionsSection = new VBox();
    private final Map<String, Button> buildOptionButtons = new HashMap<>();
    private final ScrollPane gameScrollPane;
    private final Chunk[][] chunks;
    private final GameClock gameClock;
    private final AnimationTimer clockTimer;
    private final Map<Point, Long> zoneStartMinutes;
    private final ZoneSimulation zoneSimulation = new ZoneSimulation();
    private Button slowerSpeedButton;
    private Button pauseButton;
    private Button fasterSpeedButton;
    private long lastClockFrameNanos;
    private long lastGrowthCheckMinute = -1;
    private long lastDisplayedGameMinute = -1;
    private boolean clockStarted;
    private boolean userPaused;
    private boolean pauseMenuVisible;
    private boolean tutorialVisible;
    private boolean use24HourTime;
    private Button buildTabButton;
    private Button zoneTabButton;
    private Button infoTabButton;
    private ComboBox<String> zoneTypeSelector;
    private ScrollPane informationPanel;
    private TutorialOverlay tutorialOverlay;
    
    private Canvas canvas;
    private Canvas selectedRangeCanvas;
    private Canvas interactionCanvas;
    private Group mapContent;
    private Pane mapLayer;
    private final Scale mapScale = new Scale(1, 1, 0, 0);
    private final VBox householdPopup = new VBox(6);
    private double zoomLevel = 1.0;
    private int money = STARTING_MONEY;
    private boolean nerdOptionsEnabled;
    private boolean roadPreviewActive;
    private boolean zonePreviewActive;
    private int previewStartX;
    private int previewStartY;
    
    private MapGenerator mapGen;
    
    private GridController gridController;

    public MainScreen() {
        // when load save is clicked, use the diff map gen constructor
        this(new MapGenerator(), new HashMap<>());
    }
    public MainScreen(MapGenerator mapGen, Map<Point, structureColors> grid){
        this(mapGen, grid, STARTING_MONEY);
    }

    public MainScreen(MapGenerator mapGen, Map<Point, structureColors> grid, int startingMoney) {
        this(mapGen, grid, startingMoney, 0);
    }

    public MainScreen(MapGenerator mapGen, Map<Point, structureColors> grid,
                      int startingMoney, long elapsedGameMinutes) {
        this(mapGen, grid, startingMoney, elapsedGameMinutes, new HashMap<>());
    }

    public MainScreen(MapGenerator mapGen, Map<Point, structureColors> grid,
                      int startingMoney, long elapsedGameMinutes,
                      Map<Point, Long> zoneStartMinutes) {
        this.mapGen = mapGen;
        gameClock = new GameClock(elapsedGameMinutes);
        this.zoneStartMinutes = zoneStartMinutes == null
                ? new HashMap<>() : new HashMap<>(zoneStartMinutes);
        for (Map.Entry<Point, structureColors> tile : grid.entrySet()) {
            if (tile.getValue().isZone() && !tile.getValue().isDevelopedZone()) {
                this.zoneStartMinutes.putIfAbsent(tile.getKey(), elapsedGameMinutes);
            }
        }
        clockTimer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (lastClockFrameNanos != 0) {
                    long previousGameDay = gameClock.getElapsedGameMinutes() / MINUTES_PER_DAY;
                    gameClock.advance((now - lastClockFrameNanos) / 1_000_000_000.0);
                    long currentGameDay = gameClock.getElapsedGameMinutes() / MINUTES_PER_DAY;
                    checkZoneGrowth(gameClock.getElapsedGameMinutes());
                    for (long day = previousGameDay + 1; day <= currentGameDay; day++) {
                        processSimulationDay(day * MINUTES_PER_DAY);
                    }
                } else {
                    checkZoneGrowth(gameClock.getElapsedGameMinutes());
                }
                lastClockFrameNanos = now;
                updateClockDisplay();
            }
        };
        chunks = mapGen.generateChunks();
        getStyleClass().add("main-screen");
        gridController = new GridController(grid);
        money = Math.max(0, startingMoney);
        gameScrollPane = createPanableGrid();
        setCenter(gameScrollPane);
        setBottom(createBottomPanel());
        updateMoneyLabel();
        updateCityStatusLabels();
        updateClockDisplay();
        tutorialOverlay = new TutorialOverlay();
        tutorialOverlay.setVisibilityAction(visible -> {
            tutorialVisible = visible;
            updateClockPausedState();
        });
        tutorialOverlay.setSteps(createTutorialSteps());
        tutorialOverlay.setManaged(false);
        getChildren().add(tutorialOverlay);
        widthProperty().addListener((observable, oldWidth, newWidth) ->
                resizeTutorialOverlay(newWidth.doubleValue(), getHeight()));
        heightProperty().addListener((observable, oldHeight, newHeight) ->
                resizeTutorialOverlay(getWidth(), newHeight.doubleValue()));
        resizeTutorialOverlay(getWidth(), getHeight());
        Platform.runLater(() -> {
            gameScrollPane.setHvalue(0.5);
            gameScrollPane.setVvalue(0.5);
        });
        
        // draw hashmap grid from SaveData
        drawLoadedTiles(this.canvas.getGraphicsContext2D());
    }
    
    public MapGenerator getMapGenerator(){return mapGen;}
    
    public GridController getGridController(){return gridController;}
    public int getMoney() { return money; }
    public long getElapsedGameMinutes() { return gameClock.getElapsedGameMinutes(); }
    public Map<Point, Long> getZoneStartMinutes() { return new HashMap<>(zoneStartMinutes); }

    private void processSimulationDay(long elapsedGameMinutes) {
        money += zoneSimulation.calculateDailyNetIncome(gridController.getGrid());
        updateMoneyLabel();
        updateCityStatusLabels();
    }

    private void checkZoneGrowth(long elapsedGameMinutes) {
        if (elapsedGameMinutes == lastGrowthCheckMinute) {
            return;
        }
        lastGrowthCheckMinute = elapsedGameMinutes;
        int developedCount = zoneSimulation.developMatureZones(
                gridController.getGrid(), zoneStartMinutes, elapsedGameMinutes);
        if (developedCount > 0) {
            redrawMap();
            updateCityStatusLabels();
        }
    }

    private void redrawMap() {
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());
        drawChunkGrid(gc, chunks, canvas.getWidth(), canvas.getHeight());
        drawLoadedTiles(gc);
    }

    public void startClock() {
        if (clockStarted) {
            return;
        }
        clockStarted = true;
        lastClockFrameNanos = 0;
        clockTimer.start();
        updateClockPausedState();
    }

    public void stopClock() {
        clockStarted = false;
        pauseMenuVisible = false;
        if (tutorialOverlay.isShowing()) {
            tutorialOverlay.dismiss();
        }
        lastClockFrameNanos = 0;
        clockTimer.stop();
        updateClockPausedState();
    }

    public void setPauseMenuVisible(boolean visible) {
        pauseMenuVisible = visible;
        updateClockPausedState();
    }

    public void startTutorial() {
        tutorialOverlay.showTutorial();
    }

    public boolean dismissTutorial() {
        if (!tutorialOverlay.isShowing()) {
            return false;
        }
        tutorialOverlay.dismiss();
        return true;
    }

    private void resizeTutorialOverlay(double width, double height) {
        if (tutorialOverlay != null) {
            tutorialOverlay.resizeRelocate(0, 0, width, height);
        }
    }

    private List<TutorialOverlay.Step> createTutorialSteps() {
        return List.of(
                new TutorialOverlay.Step("Build your city",
                        "Use Build for roads and services, or Zone for areas that grow into homes and businesses. "
                                + "Choose an option, then click or drag on the map.",
                        () -> buildTabButton, this::selectBuildTabForTutorial),
                new TutorialOverlay.Step("Power plants",
                        "A power plant supplies buildings within 25 tiles. Its highlighted circle previews the coverage area. It costs $6 per in-game day plus $1 for each active building it supplies.",
                        () -> buildOptionButtons.get("Power Plant"), this::selectBuildTabForTutorial),
                new TutorialOverlay.Step("Water towers: essential too",
                        "Water towers cover 16 tiles. Every developed home, business, and non-utility service needs BOTH power and water. "
                                + "Without either one, it is inactive and produces no income, jobs, or service effects. Water towers cost $5 per day plus $1 for each active building they supply.",
                        () -> buildOptionButtons.get("Water Tower"), this::selectBuildTabForTutorial),
                new TutorialOverlay.Step("Zones need roads and time",
                        "Choose Residential, Industrial, or Commercial here, then place zones beside a road. "
                                + "They develop over time when their requirements are met; denser homes need stronger safety, health, and fire services. "
                                + "You can also upgrade developed homes when services and jobs meet the next tier's requirements.",
                        () -> zoneTypeSelector, this::selectZoneTabForTutorial),
                new TutorialOverlay.Step("Check the information panel",
                        "Selecting a tool shows its cost and effect. Click a developed home or business on the map to inspect its productivity and impact.",
                        () -> informationPanel, null),
                new TutorialOverlay.Step("Jobs affect housing growth",
                        "Active industrial and commercial businesses each provide 10 jobs. Residential growth is limited so unemployment stays at or below 10; build businesses as your population grows.",
                        () -> jobsLabel, null),
                new TutorialOverlay.Step("Income and upkeep",
                        "Powered and watered homes and businesses earn income each in-game day. Active services charge a daily base upkeep plus $1 per active building in their service range; watch your budget as the city grows.",
                        () -> moneyLabel, null),
                new TutorialOverlay.Step("Control the simulation",
                        "Use pause and speed controls to manage time. Daily income, upkeep, and zone growth are settled as the simulation advances. You can reopen this tutorial any time.",
                        () -> pauseButton, null));
    }

    private void selectBuildTabForTutorial() {
        selectTab(buildTabButton, createBuildOptions());
    }

    private void selectZoneTabForTutorial() {
        selectTab(zoneTabButton, createZoneOptions());
    }

    public boolean cancelBuildingSelection() {
        if ("Nothing selected".equals(selectedOption.getText())) {
            return false;
        }

        cancelPlacementPreview();
        selectedOption.setText("Nothing selected");
        selectedDescriptionLabel.setText("Select an item to see what it does.");
        selectedEffectLabel.setText("");
        selectedCostLabel.setText("Cost: --");
        selectedCoverageLabel.setText("Hover over a tile to inspect coverage.");
        statusLabel.setText("Building cancelled");
        return true;
    }

    public void set24HourTimeEnabled(boolean enabled) {
        use24HourTime = enabled;
        lastDisplayedGameMinute = -1;
        updateClockDisplay();
    }

    private void updateClockPausedState() {
        gameClock.setPaused(!clockStarted || userPaused || pauseMenuVisible || tutorialVisible);
        updatePauseButton();
    }

    private void updateClockDisplay() {
        long elapsedGameMinutes = gameClock.getElapsedGameMinutes();
        if (lastDisplayedGameMinute != elapsedGameMinutes) {
            timeLabel.setText("| " + gameClock.getDisplayTime(use24HourTime));
            lastDisplayedGameMinute = elapsedGameMinutes;
        }
    }

    private void updateSpeedButtons() {
        updateSpeedButton(slowerSpeedButton, 0.5);
        updateSpeedButton(fasterSpeedButton, 2.0);
    }

    private void updateSpeedButton(Button button, double speed) {
        if (button == null) {
            return;
        }
        button.getStyleClass().remove("selected");
        if (gameClock.getSpeed() == speed) {
            button.getStyleClass().add("selected");
        }
    }

    private void updatePauseButton() {
        if (pauseButton == null) {
            return;
        }
        boolean paused = gameClock.isPaused();
        pauseButton.setText(paused ? "▶" : "||");
        pauseButton.setAccessibleText(paused ? "Resume simulation" : "Pause simulation");
    }

    private void updateMoneyLabel() {
        moneyLabel.setText(String.format("Money: $%,d", money));
    }

    private void updateCityStatusLabels() {
        populationLabel.setText("| Pop "
                + zoneSimulation.calculatePopulation(gridController.getGrid()));
        jobsLabel.setText("| Open jobs "
                + zoneSimulation.calculateAvailableJobs(gridController.getGrid()));
    }
    
    private ScrollPane createPanableGrid(){
        ScrollPane grid = new ScrollPane();
        
        grid.setPannable(true);
        //grid.setPrefSize(300, 300);
        this.canvas = createCanvas();
        this.selectedRangeCanvas = new Canvas(canvas.getWidth(), canvas.getHeight());
        this.interactionCanvas = new Canvas(canvas.getWidth(), canvas.getHeight());
        selectedRangeCanvas.setMouseTransparent(true);
        mapContent = new Group(canvas, selectedRangeCanvas, interactionCanvas, householdPopup);
        mapContent.setManaged(false);
        mapContent.getTransforms().add(mapScale);
        householdPopup.getStyleClass().add("household-popup");
        householdPopup.setPrefWidth(300);
        householdPopup.setVisible(false);
        householdPopup.setManaged(false);
        householdPopup.setMouseTransparent(false);
        mapLayer = new Pane(mapContent);
        updateMapLayerSize();
        grid.setContent(mapLayer);
        addCanvasInteractionHandlers();

        grid.setFitToWidth(false);
        grid.setFitToHeight(false);
        grid.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        grid.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        grid.viewportBoundsProperty().addListener((observable, oldBounds, newBounds) ->
                enforceMinimumZoom(grid));
        grid.addEventFilter(ScrollEvent.SCROLL, event -> {
            if (!event.isControlDown() || event.getDeltaY() == 0) {
                return;
            }
            zoomAt(grid, event.getSceneX(), event.getSceneY(),
                    Math.exp(event.getDeltaY() * 0.002));
            event.consume();
        });
        grid.addEventFilter(ZoomEvent.ZOOM, event -> {
            zoomAt(grid, event.getSceneX(), event.getSceneY(), event.getZoomFactor());
            event.consume();
        });
        
        grid.getStyleClass().add("scroll-pane");
        
        return grid;
    }

    private void updateMapLayerSize() {
        double width = canvas.getWidth() * zoomLevel;
        double height = canvas.getHeight() * zoomLevel;
        mapLayer.setMinSize(width, height);
        mapLayer.setPrefSize(width, height);
        mapLayer.setMaxSize(width, height);
    }

    private double minimumZoom(ScrollPane scrollPane) {
        double viewportWidth = scrollPane.getViewportBounds().getWidth();
        double viewportHeight = scrollPane.getViewportBounds().getHeight();
        if (viewportWidth <= 0 || viewportHeight <= 0) {
            return 0.01;
        }
        return Math.max(viewportWidth / canvas.getWidth(), viewportHeight / canvas.getHeight());
    }

    private void enforceMinimumZoom(ScrollPane scrollPane) {
        setZoom(Math.max(zoomLevel, minimumZoom(scrollPane)));
    }

    private void setZoom(double newZoom) {
        if (newZoom == zoomLevel) {
            return;
        }
        zoomLevel = newZoom;
        mapScale.setX(zoomLevel);
        mapScale.setY(zoomLevel);
        updateMapLayerSize();
    }

    private void zoomAt(ScrollPane scrollPane, double sceneX, double sceneY, double factor) {
        javafx.geometry.Bounds viewport = scrollPane.getViewportBounds();
        Point2D pointer = scrollPane.sceneToLocal(sceneX, sceneY);
        if (!viewport.contains(pointer)) {
            pointer = new Point2D(viewport.getMinX() + viewport.getWidth() / 2,
                    viewport.getMinY() + viewport.getHeight() / 2);
        }
        Point2D anchor = scrollPane.localToScene(pointer);
        Point2D mapPoint = mapLayer.sceneToLocal(anchor.getX(), anchor.getY());
        double mapX = mapPoint.getX() / zoomLevel;
        double mapY = mapPoint.getY() / zoomLevel;
        double pointerX = pointer.getX() - viewport.getMinX();
        double pointerY = pointer.getY() - viewport.getMinY();
        double minZoom = minimumZoom(scrollPane);
        double newZoom = Math.max(minZoom,
                Math.min(Math.max(MAX_ZOOM, minZoom), zoomLevel * factor));
        if (newZoom == zoomLevel) {
            return;
        }

        setZoom(newZoom);
        scrollPane.applyCss();
        scrollPane.layout();
        scrollPane.setHvalue(scrollValue(mapX * zoomLevel - pointerX,
                mapLayer.getWidth() - scrollPane.getViewportBounds().getWidth(),
                scrollPane.getHmin(), scrollPane.getHmax()));
        scrollPane.setVvalue(scrollValue(mapY * zoomLevel - pointerY,
                mapLayer.getHeight() - scrollPane.getViewportBounds().getHeight(),
                scrollPane.getVmin(), scrollPane.getVmax()));
    }

    private double scrollValue(double offset, double contentRange, double minimum, double maximum) {
        if (contentRange <= 0) {
            return minimum;
        }
        double proportion = Math.max(0, Math.min(1, offset / contentRange));
        return minimum + proportion * (maximum - minimum);
    }

    private void drawLoadedTiles(GraphicsContext gc){
        Map<Point, structureColors> grid = gridController.getGrid();
        for(Point i : grid.keySet()){
            drawStructureTile(i.getX(), i.getY(), grid.get(i), gc);
        }
    }

    private void drawStructureTile(int tileX, int tileY, structureColors structure,
                                   GraphicsContext gc) {
        int structColor = structure.getHexColor();
        Color color = Color.rgb((structColor >> 16) & 0xff,
                (structColor >> 8) & 0xff, structColor & 0xff);
        double pixelX = tileX * TILE_SIZE;
        double pixelY = tileY * TILE_SIZE;
        if (structure.isZone()) {
            gc.setFill(color.deriveColor(0, 1, 1, 0.4));
            gc.fillRect(pixelX, pixelY, TILE_SIZE, TILE_SIZE);
            if (structure.isDevelopedZone()) {
                gc.setFill(color);
                gc.fillRect(pixelX + TILE_SIZE / 4.0, pixelY + TILE_SIZE / 4.0,
                        TILE_SIZE / 2.0, TILE_SIZE / 2.0);
                drawBuildingDetails(gc, structure, color, pixelX, pixelY);
            } else {
                gc.setStroke(color.deriveColor(0, 0.8, 0.7, 0.8));
                gc.setLineWidth(1);
                gc.strokeLine(pixelX + 3, pixelY + 4, pixelX + 7, pixelY + 4);
                gc.strokeLine(pixelX + 9, pixelY + 11, pixelX + 13, pixelY + 11);
            }
        } else {
            gc.setFill(color);
            gc.fillRect(pixelX, pixelY, TILE_SIZE, TILE_SIZE);
            drawBuildingDetails(gc, structure, color, pixelX, pixelY);
        }
    }

    private void drawBuildingDetails(GraphicsContext gc, structureColors structure,
                                    Color color, double x, double y) {
        switch (structure) {
            case ROAD -> { }
            case PARK -> drawParkDetails(gc, x, y);
            case HOUSE, TOWNHOUSE, APARTMENT,
                    LOW_RESIDENTIAL_HOME, MEDIUM_RESIDENTIAL_HOME, HIGH_RESIDENTIAL_HOME ->
                    drawResidentialDetails(gc, structure, color, x, y);
            case INDUSTRIAL, INDUSTRIAL_BUSINESS -> drawFactoryDetails(gc, color, x, y);
            case STORE, COMMERCIAL, COMMERCIAL_BUSINESS -> drawShopDetails(gc, color, x, y);
            case POWERPLANT -> drawPowerPlantDetails(gc, color, x, y);
            case WATERTOWER -> drawWaterTowerDetails(gc, x, y);
            default -> drawCivicBuildingDetails(gc, structure, color, x, y);
        }
    }

    private void drawResidentialDetails(GraphicsContext gc, structureColors structure,
                                        Color color, double x, double y) {
        boolean apartment = structure == structureColors.APARTMENT
                || structure == structureColors.HIGH_RESIDENTIAL_HOME;
        Color shadow = Color.rgb(48, 56, 61);
        Color window = Color.rgb(237, 232, 184);
        if (apartment) {
            gc.setFill(shadow);
            gc.fillRect(x + 3, y + 1, 10, 14);
            gc.setFill(color.deriveColor(0, 1, 1.25, 1));
            gc.fillRect(x + 4, y + 2, 8, 12);
            for (int row = 0; row < 3; row++) {
                gc.setFill(window);
                gc.fillRect(x + 5, y + 3 + row * 3, 2, 2);
                gc.fillRect(x + 9, y + 3 + row * 3, 2, 2);
            }
            gc.setFill(shadow);
            gc.fillRect(x + 7, y + 11, 2, 4);
        } else {
            gc.setFill(shadow);
            gc.fillRect(x + 3, y + 6, 10, 8);
            gc.setFill(color.deriveColor(0, 0.9, 1.2, 1));
            gc.fillPolygon(new double[]{x + 2, x + 8, x + 14},
                    new double[]{y + 7, y + 2, y + 7}, 3);
            gc.fillRect(x + 4, y + 7, 8, 6);
            gc.setFill(window);
            gc.fillRect(x + 5, y + 8, 2, 2);
            gc.fillRect(x + 9, y + 8, 2, 2);
            gc.setFill(shadow);
            gc.fillRect(x + 7, y + 10, 2, 4);
        }
    }

    private void drawFactoryDetails(GraphicsContext gc, Color color, double x, double y) {
        gc.setFill(Color.rgb(48, 53, 56));
        gc.fillRect(x + 2, y + 7, 12, 8);
        gc.setFill(color.deriveColor(0, 0.85, 0.8, 1));
        gc.fillRect(x + 3, y + 8, 10, 6);
        gc.fillRect(x + 4, y + 3, 3, 5);
        gc.setFill(Color.rgb(210, 218, 210));
        gc.fillRect(x + 4, y + 5, 2, 2);
        gc.setFill(Color.rgb(226, 218, 173));
        gc.fillRect(x + 8, y + 10, 2, 2);
        gc.fillRect(x + 11, y + 10, 1, 2);
    }

    private void drawShopDetails(GraphicsContext gc, Color color, double x, double y) {
        gc.setFill(Color.rgb(52, 54, 59));
        gc.fillRect(x + 3, y + 4, 10, 11);
        gc.setFill(color.deriveColor(0, 0.8, 1.2, 1));
        gc.fillRect(x + 4, y + 5, 8, 9);
        gc.setFill(Color.rgb(248, 225, 133));
        gc.fillRect(x + 3, y + 4, 10, 3);
        gc.setFill(Color.rgb(194, 66, 54));
        gc.fillRect(x + 3, y + 6, 3, 2);
        gc.fillRect(x + 9, y + 6, 4, 2);
        gc.setFill(Color.rgb(60, 67, 72));
        gc.fillRect(x + 7, y + 9, 2, 5);
    }

    private void drawParkDetails(GraphicsContext gc, double x, double y) {
        gc.setFill(Color.rgb(93, 66, 43));
        gc.fillRect(x + 7, y + 8, 3, 6);
        gc.setFill(Color.rgb(38, 111, 54));
        gc.fillOval(x + 3, y + 2, 8, 8);
        gc.fillOval(x + 7, y + 4, 7, 7);
        gc.setFill(Color.rgb(179, 214, 116));
        gc.fillRect(x + 5, y + 4, 2, 2);
        gc.fillRect(x + 10, y + 6, 2, 2);
    }

    private void drawPowerPlantDetails(GraphicsContext gc, Color color, double x, double y) {
        drawFactoryDetails(gc, color, x, y);
        gc.setFill(Color.rgb(63, 72, 73));
        gc.fillRect(x + 10, y + 2, 3, 7);
        gc.setFill(Color.rgb(220, 236, 196, 0.75));
        gc.fillOval(x + 9, y, 4, 3);
    }

    private void drawWaterTowerDetails(GraphicsContext gc, double x, double y) {
        gc.setStroke(Color.rgb(49, 75, 84));
        gc.setLineWidth(1.5);
        gc.strokeLine(x + 5, y + 7, x + 4, y + 15);
        gc.strokeLine(x + 11, y + 7, x + 12, y + 15);
        gc.strokeLine(x + 4, y + 12, x + 12, y + 12);
        gc.setFill(Color.rgb(67, 164, 183));
        gc.fillRoundRect(x + 3, y + 2, 10, 6, 2, 2);
        gc.setFill(Color.rgb(194, 239, 238));
        gc.fillRect(x + 5, y + 3, 5, 1);
    }

    private void drawCivicBuildingDetails(GraphicsContext gc, structureColors structure,
                                          Color color, double x, double y) {
        gc.setFill(Color.rgb(52, 58, 64));
        gc.fillRect(x + 2, y + 5, 12, 10);
        gc.setFill(color.deriveColor(0, 0.9, 1.2, 1));
        gc.fillRect(x + 3, y + 6, 10, 8);
        gc.setFill(Color.rgb(238, 233, 184));
        gc.fillRect(x + 4, y + 8, 2, 2);
        gc.fillRect(x + 10, y + 8, 2, 2);
        gc.setFill(Color.rgb(52, 58, 64));
        gc.fillRect(x + 7, y + 10, 2, 5);
        if (structure == structureColors.HOSPITAL
                || structure == structureColors.FIRESTATION) {
            gc.setFill(Color.rgb(255, 255, 255));
            gc.fillRect(x + 7, y + 1, 2, 6);
            gc.fillRect(x + 5, y + 3, 6, 2);
            if (structure == structureColors.FIRESTATION) {
                gc.setFill(Color.rgb(205, 48, 42));
                gc.fillRect(x + 8, y + 3, 1, 2);
            }
        } else if (structure == structureColors.SCHOOL) {
            gc.setFill(Color.rgb(246, 210, 91));
            gc.fillPolygon(new double[]{x + 7, x + 9, x + 7},
                    new double[]{y + 1, y + 2, y + 3}, 3);
        }
    }
    
    private boolean buildTile(int tileX, int tileY, structureColors structEnum,
                              GraphicsContext gc, boolean replace) {
        if (structEnum == structureColors.BLACK) {
            statusLabel.setText("N/A");
            return false;
        }
        Biome biome = biomeAt(tileX, tileY);
        if (!replace && !biome.isBuildable()) {
            statusLabel.setText("You cannot build on " + biome);
            return false;
        }
        int cost = structEnum.getBuildCost(biome);
        if (!replace && money < cost) {
            statusLabel.setText(String.format("Not enough money for %s ($%,d)",
                    selectedOption.getText(), cost));
            return false;
        }
        if (gridController.createTile(tileX, tileY, structEnum, replace)) {
            Point location = new Point(tileX, tileY);
            drawStructureTile(tileX, tileY, structEnum, gc);
            if (structEnum.isZone() && !structEnum.isDevelopedZone()) {
                zoneStartMinutes.put(location, gameClock.getElapsedGameMinutes());
            } else {
                zoneStartMinutes.remove(location);
            }
            if (!replace) {
                money -= cost;
                updateMoneyLabel();
                statusLabel.setText(String.format("%s built for $%,d",
                        selectedOption.getText(), cost));
            }
            updateCityStatusLabels();
            return true;
        }
        return false;
    }

    public void setNerdOptionsEnabled(boolean enabled) {
        nerdOptionsEnabled = enabled;
        nerdInfoLabel.setVisible(enabled);
        nerdInfoLabel.setManaged(enabled);
        if (enabled && nerdInfoLabel.getText().isEmpty()) {
            nerdInfoLabel.setText("Tile: --, -- | Chunk: --, --");
        } else if (!enabled) {
            nerdInfoLabel.setText("");
        }
    }

    private void updateNerdInfo(double x, double y) {
        if (!nerdOptionsEnabled) {
            return;
        }
        Point tile = tileAt(x, y);
        int chunkX = tile.getX() / Chunk.SIZE;
        int chunkY = tile.getY() / Chunk.SIZE;
        nerdInfoLabel.setText(String.format("Tile: %d, %d | Chunk: %d, %d",
                tile.getX(), tile.getY(), chunkX, chunkY));
    }

    private Biome biomeAt(int tileX, int tileY) {
        return chunks[tileY / Chunk.SIZE][tileX / Chunk.SIZE]
                .getBiome(tileX % Chunk.SIZE, tileY % Chunk.SIZE);
    }

    private void updateSelectedStructureInfo() {
        String selection = selectedOption.getText();
        if ("Demolish".equals(selection)) {
            selectedDescriptionLabel.setText("Remove a structure from the map and recover 80% of its construction cost.");
            selectedEffectLabel.setText("Effect: refunds 80% of adjusted construction cost.");
            selectedCostLabel.setText("Refund: 80% of construction cost");
            return;
        }

        structureColors structure = getStructureEnum(selection);
        if (structure == structureColors.BLACK) {
            selectedDescriptionLabel.setText("Select a building or zone to see what it does.");
            selectedEffectLabel.setText("");
            selectedCostLabel.setText("Cost: --");
            return;
        }
        selectedDescriptionLabel.setText(structure.getDescription());
        selectedEffectLabel.setText(structure.getServiceEffect());
        selectedCostLabel.setText(String.format("Base cost per tile: $%,d", structure.getDefaultCost()));
    }

    private void updateCostForTile(int tileX, int tileY) {
        updateCoverageInfoForTile(new Point(tileX, tileY));
        String selection = selectedOption.getText();
        Biome biome = biomeAt(tileX, tileY);
        if ("Demolish".equals(selection)) {
            structureColors placed = gridController.getGrid().get(new Point(tileX, tileY));
            if (placed == null || placed == structureColors.BLACK) {
                selectedCostLabel.setText("Select a built tile to demolish");
            } else {
                selectedCostLabel.setText(String.format("Refund on %s: $%,d",
                        biome, placed.getDemolitionRefund(biome)));
            }
            return;
        }

        structureColors structure = getStructureEnum(selection);
        if (structure == structureColors.BLACK) {
            return;
        }
        if (!biome.isBuildable()) {
            selectedCostLabel.setText("Cannot build on " + biome);
            return;
        }
        selectedCostLabel.setText(String.format("Cost on %s: $%,d (base $%,d)",
                biome, structure.getBuildCost(biome), structure.getDefaultCost()));
    }

    private void updateCoverageInfoForTile(Point location) {
        Map<Point, structureColors> grid = gridController.getGrid();
        structureColors structure = grid.get(location);
        String productivity = structure == null || structure == structureColors.ROAD
                || (structure.isZone() && !structure.isDevelopedZone())
                ? "" : " Productivity: "
                + (zoneSimulation.isProductive(grid, location) ? "active." : "needs power and water.");
        selectedCoverageLabel.setText(String.format(
                "Tile (%d, %d) | Power: %s; Water: %s.%s\nHappiness: %d%%; Health: %d%%; "
                        + "Fire safety: %d%%; Safety: %d%%.",
                location.getX(), location.getY(),
                zoneSimulation.hasPowerCoverage(grid, location) ? "covered" : "not covered",
                zoneSimulation.hasWaterCoverage(grid, location) ? "covered" : "not covered",
                productivity,
                zoneSimulation.calculateHappinessScore(grid, location),
                zoneSimulation.calculateHealthScore(grid, location),
                zoneSimulation.calculateFireSafetyScore(grid, location),
                zoneSimulation.calculateSafetyScore(grid, location)));
    }

    private void demolishTile(int tileX, int tileY) {
        structureColors removed = gridController.removeTile(tileX, tileY);
        if (removed == null || removed == structureColors.BLACK) {
            statusLabel.setText("There is no building to demolish here");
            selectedCostLabel.setText("Select a built tile to demolish");
            return;
        }

        int refund = removed.getDemolitionRefund(biomeAt(tileX, tileY));
        zoneStartMinutes.remove(new Point(tileX, tileY));
        money += refund;
        updateMoneyLabel();
        updateCityStatusLabels();
        restoreBiomeTile(tileX, tileY);
        statusLabel.setText(String.format("Structure demolished; refunded $%,d", refund));
        selectedCostLabel.setText(String.format("Last refund: $%,d", refund));
    }

    private void restoreBiomeTile(int tileX, int tileY) {
        double pixelX = tileX * TILE_SIZE;
        double pixelY = tileY * TILE_SIZE;
        GraphicsContext gc = canvas.getGraphicsContext2D();
        drawBiomeTile(gc, biomeAt(tileX, tileY), pixelX, pixelY, tileX, tileY);
        gc.setStroke(Color.rgb(30, 30, 30, 0.35));
        gc.setLineWidth(0.5);
        gc.strokeRect(pixelX, pixelY, TILE_SIZE, TILE_SIZE);
    }

    private Canvas createCanvas() {
        int chunksWide = chunks[0].length;
        int chunksHigh = chunks.length;
        int tilesWide = chunksWide * Chunk.SIZE;
        int tilesHigh = chunksHigh * Chunk.SIZE;
        Canvas canvas = new Canvas(tilesWide * TILE_SIZE, tilesHigh * TILE_SIZE);
        GraphicsContext gc = canvas.getGraphicsContext2D();

        drawChunkGrid(gc, chunks, canvas.getWidth(), canvas.getHeight());
    
        return canvas;
    }

    private void addCanvasInteractionHandlers() {
        interactionCanvas.setOnMouseMoved(event -> {
            drawPlacementPreview(event.getX(), event.getY());
            updateNerdInfo(event.getX(), event.getY());
            Point tile = tileAt(event.getX(), event.getY());
            updateCostForTile(tile.getX(), tile.getY());
        });
        interactionCanvas.setOnMouseExited(event -> {
            interactionCanvas.getGraphicsContext2D().clearRect(
                    0, 0, interactionCanvas.getWidth(), interactionCanvas.getHeight());
            nerdInfoLabel.setText(nerdOptionsEnabled ? "Tile: --, -- | Chunk: --, --" : "");
            updateSelectedStructureInfo();
            selectedCoverageLabel.setText("Hover over a tile to inspect coverage.");
        });
        interactionCanvas.setOnMouseClicked(event -> {
            if (event.getButton() != MouseButton.PRIMARY) {
                return;
            }

            hideHouseholdPopup();
            clearSelectedServiceRange();
            Point tile = tileAt(event.getX(), event.getY());
            int tileX = tile.getX();
            int tileY = tile.getY();
            String selection = selectedOption.getText();
            if ("Demolish".equals(selection)) {
                demolishTile(tileX, tileY);
                event.consume();
                return;
            }
            structureColors placedStructure = gridController.getGrid().get(tile);
            if (placedStructure != null && placedStructure.isResidentialHome()) {
                showHouseholdPopup(tile, placedStructure);
                event.consume();
                return;
            }
            if (isIndustrialOrCommercialTile(placedStructure)) {
                showBusinessPopup(tile, placedStructure);
                event.consume();
                return;
            }
            if (placedStructure != null && getServiceRange(placedStructure) > 0) {
                drawSelectedServiceRange(tile, placedStructure);
                statusLabel.setText("Building radius shown");
                event.consume();
                return;
            }
            if ("Road".equals(selection)) {
                handleRoadClick(tileX, tileY, event.getX(), event.getY());
                event.consume();
                return;
            }
            structureColors selectedStructure = getStructureEnum(selection);
            if (selectedStructure.isZone()) {
                handleZoneClick(tileX, tileY, selectedStructure, event.getX(), event.getY());
                event.consume();
                return;
            }
            cancelPlacementPreview();
            boolean built = buildTile(tileX, tileY, selectedStructure,
                    canvas.getGraphicsContext2D(), false);
            if (built && getServiceRange(selectedStructure) > 0) {
                drawServiceRangePreview(tileX, tileY, selectedStructure);
            }
        });
    }

    private void handleRoadClick(int tileX, int tileY, double pointerX, double pointerY) {
        if (!roadPreviewActive) {
            roadPreviewActive = true;
            zonePreviewActive = false;
            previewStartX = tileX;
            previewStartY = tileY;
            statusLabel.setText("Select the end of the road line");
        } else {
            int roadsBuilt = drawRoadLine(previewStartX, previewStartY, tileX, tileY);
            cancelPlacementPreview();
            statusLabel.setText(String.format("Road line placed: %d tile(s)", roadsBuilt));
        }
        drawPlacementPreview(pointerX, pointerY);
    }

    private void handleZoneClick(int tileX, int tileY, structureColors zone,
                                 double pointerX, double pointerY) {
        if (!zonePreviewActive) {
            zonePreviewActive = true;
            roadPreviewActive = false;
            previewStartX = tileX;
            previewStartY = tileY;
            statusLabel.setText("Select the opposite corner of the zone");
        } else {
            int minimumX = Math.min(previewStartX, tileX);
            int maximumX = Math.max(previewStartX, tileX);
            int minimumY = Math.min(previewStartY, tileY);
            int maximumY = Math.max(previewStartY, tileY);
            int totalTiles = (maximumX - minimumX + 1) * (maximumY - minimumY + 1);
            int placedTiles = 0;
            long scheduledStartMinute = gameClock.getElapsedGameMinutes();
            GraphicsContext gc = canvas.getGraphicsContext2D();
            for (int x = minimumX; x <= maximumX; x++) {
                for (int y = minimumY; y <= maximumY; y++) {
                    if (buildTile(x, y, zone, gc, false)) {
                        zoneStartMinutes.put(new Point(x, y), scheduledStartMinute);
                        scheduledStartMinute += ZoneSimulation.DEVELOPMENT_INTERVAL_MINUTES;
                        placedTiles++;
                    }
                }
            }
            cancelPlacementPreview();
            statusLabel.setText(String.format("Zone placed on %d of %d tile(s)",
                    placedTiles, totalTiles));
        }
        drawPlacementPreview(pointerX, pointerY);
    }

    private Point tileAt(double x, double y) {
        int tilesWide = chunks[0].length * Chunk.SIZE;
        int tilesHigh = chunks.length * Chunk.SIZE;
        int tileX = Math.max(0, Math.min((int) (x / TILE_SIZE), tilesWide - 1));
        int tileY = Math.max(0, Math.min((int) (y / TILE_SIZE), tilesHigh - 1));
        return new Point(tileX, tileY);
    }

    private void drawHoverHighlight(double x, double y) {
        Point tile = tileAt(x, y);
        GraphicsContext gc = interactionCanvas.getGraphicsContext2D();
        gc.clearRect(0, 0, interactionCanvas.getWidth(), interactionCanvas.getHeight());
        gc.setFill(Color.rgb(255, 255, 255, 0.3));
        gc.fillRect(tile.getX() * TILE_SIZE, tile.getY() * TILE_SIZE, TILE_SIZE, TILE_SIZE);
        gc.setStroke(Color.rgb(255, 235, 80, 0.95));
        gc.setLineWidth(2);
        gc.strokeRect(tile.getX() * TILE_SIZE + 1, tile.getY() * TILE_SIZE + 1,
                TILE_SIZE - 2, TILE_SIZE - 2);
    }

    private void drawServiceRangePreview(int tileX, int tileY, structureColors structure) {
        GraphicsContext gc = interactionCanvas.getGraphicsContext2D();
        gc.clearRect(0, 0, interactionCanvas.getWidth(), interactionCanvas.getHeight());
        int serviceRange = getServiceRange(structure);
        double radius = serviceRange * TILE_SIZE;
        double centerX = (tileX + 0.5) * TILE_SIZE;
        double centerY = (tileY + 0.5) * TILE_SIZE;
        Color rangeColor = getServiceRangeColor(structure);
        gc.setFill(Color.color(rangeColor.getRed(), rangeColor.getGreen(),
                rangeColor.getBlue(), 0.12));
        gc.fillOval(centerX - radius, centerY - radius, radius * 2, radius * 2);
        gc.setStroke(rangeColor.deriveColor(0, 1, 1, 0.85));
        gc.setLineWidth(2);
        gc.strokeOval(centerX - radius, centerY - radius, radius * 2, radius * 2);
        gc.setFill(Color.rgb(255, 255, 255, 0.3));
        gc.fillRect(tileX * TILE_SIZE, tileY * TILE_SIZE, TILE_SIZE, TILE_SIZE);
        gc.setStroke(Color.rgb(255, 235, 80, 0.95));
        gc.setLineWidth(2);
        gc.strokeRect(tileX * TILE_SIZE + 1, tileY * TILE_SIZE + 1,
                TILE_SIZE - 2, TILE_SIZE - 2);
    }

    private void drawSelectedServiceRange(Point location, structureColors structure) {
        GraphicsContext gc = selectedRangeCanvas.getGraphicsContext2D();
        int serviceRange = getServiceRange(structure);
        double radius = serviceRange * TILE_SIZE;
        double centerX = (location.getX() + 0.5) * TILE_SIZE;
        double centerY = (location.getY() + 0.5) * TILE_SIZE;
        Color rangeColor = getServiceRangeColor(structure);
        gc.setFill(Color.color(rangeColor.getRed(), rangeColor.getGreen(),
                rangeColor.getBlue(), 0.12));
        gc.fillOval(centerX - radius, centerY - radius, radius * 2, radius * 2);
        gc.setStroke(rangeColor.deriveColor(0, 1, 1, 0.85));
        gc.setLineWidth(2);
        gc.strokeOval(centerX - radius, centerY - radius, radius * 2, radius * 2);
        gc.setStroke(Color.rgb(255, 235, 80, 0.95));
        gc.strokeRect(location.getX() * TILE_SIZE + 1, location.getY() * TILE_SIZE + 1,
                TILE_SIZE - 2, TILE_SIZE - 2);
    }

    private void clearSelectedServiceRange() {
        selectedRangeCanvas.getGraphicsContext2D().clearRect(
                0, 0, selectedRangeCanvas.getWidth(), selectedRangeCanvas.getHeight());
    }

    private void drawPlacementPreview(double x, double y) {
        Point tile = tileAt(x, y);
        if (roadPreviewActive) {
            drawRoadPreview(tile.getX(), tile.getY());
        } else if (zonePreviewActive) {
            drawZonePreview(tile.getX(), tile.getY(), getStructureEnum(selectedOption.getText()));
        } else {
            structureColors structure = getStructureEnum(selectedOption.getText());
            if (getServiceRange(structure) > 0) {
                drawServiceRangePreview(tile.getX(), tile.getY(), structure);
            } else {
                drawHoverHighlight(x, y);
            }
        }
    }

    private int getServiceRange(structureColors structure) {
        return switch (structure) {
            case POPOSTATION -> ZoneSimulation.POLICE_STATION_RANGE;
            case PARK, HOSPITAL, FIRESTATION -> ZoneSimulation.COMMUNITY_SERVICE_RANGE;
            case POWERPLANT -> ZoneSimulation.POWER_PLANT_RANGE;
            case WATERTOWER -> ZoneSimulation.WATER_TOWER_RANGE;
            case SCHOOL -> ZoneSimulation.SCHOOL_RANGE;
            case STADIUM -> ZoneSimulation.STADIUM_RANGE;
            default -> 0;
        };
    }

    private Color getServiceRangeColor(structureColors structure) {
        return switch (structure) {
            case POPOSTATION -> Color.rgb(45, 115, 230);
            case PARK -> Color.rgb(45, 165, 80);
            case HOSPITAL -> Color.rgb(220, 65, 75);
            case FIRESTATION -> Color.rgb(240, 125, 45);
            case POWERPLANT -> Color.rgb(235, 190, 45);
            case WATERTOWER -> Color.rgb(45, 180, 195);
            case SCHOOL -> Color.rgb(145, 90, 200);
            case STADIUM -> Color.rgb(30, 150, 145);
            default -> Color.rgb(45, 115, 230);
        };
    }

    private void showHouseholdPopup(Point location, structureColors home) {
        int population = home.getPopulation();
        Map<Point, structureColors> grid = gridController.getGrid();
        boolean productive = zoneSimulation.isProductive(grid, location);
        int income = (int) Math.round(zoneSimulation.calculateDailyIncomeAt(grid, location));
        int safety = zoneSimulation.calculateSafetyScore(grid, location);
        int health = zoneSimulation.calculateHealthScore(grid, location);
        int fireSafety = zoneSimulation.calculateFireSafetyScore(grid, location);
        int safetyRequired = getHouseSafetyRequirement(home);
        int healthRequired = getHouseHealthRequirement(home);
        int fireRequired = getHouseFireRequirement(home);
        int growthBonus = zoneSimulation.getGrowthSpeedBonusPercent(grid, location);
        String householdType = switch (home) {
            case TOWNHOUSE, MEDIUM_RESIDENTIAL_HOME -> "Townhome household";
            case APARTMENT, HIGH_RESIDENTIAL_HOME -> "Apartment household";
            default -> "Household";
        };

        List<Node> details = new ArrayList<>(List.of(
                new Label(householdType),
                new Label("Residents: " + population),
                new Label(String.format("Income: $%,d per in-game day", income)),
                new Label("Productivity: " + (productive ? "active" : "needs power and water")),
                new Label(String.format("Happiness: %d%%; growth speed +%d%% (not required)",
                        zoneSimulation.calculateHappinessScore(grid, location), growthBonus)),
                new Label(String.format("Health: %d%%; %s", health,
                        requirementStatus(health, healthRequired))),
                new Label(String.format("Fire safety: %d%%; %s", fireSafety,
                        requirementStatus(fireSafety, fireRequired))),
                new Label(String.format("Safety: %d%%; %s", safety,
                        requirementStatus(safety, safetyRequired))),
                new Label("Citywide jobs available: "
                        + zoneSimulation.calculateAvailableJobs(grid))));

        structureColors upgradeTarget = zoneSimulation.getResidentialUpgradeTarget(home);
        if (upgradeTarget == null) {
            details.add(new Label("This home is already at maximum density."));
        } else {
            int upgradeCost = zoneSimulation.getResidentialUpgradeCost(home, biomeAt(
                    location.getX(), location.getY()));
            boolean requirementsMet = zoneSimulation.meetsResidentialUpgradeRequirements(
                    grid, location);
            Label upgradeRequirements = new Label(getUpgradeRequirementsText(
                    grid, location, upgradeTarget));
            upgradeRequirements.setWrapText(true);
            Button upgradeButton = new Button(String.format("Upgrade to %s ($%,d)",
                    getResidentialHomeName(upgradeTarget), upgradeCost));
            upgradeButton.getStyleClass().add("option-button");
            upgradeButton.setMaxWidth(Double.MAX_VALUE);
            upgradeButton.setDisable(!requirementsMet || money < upgradeCost);
            upgradeButton.setOnAction(event -> {
                event.consume();
                upgradeResidentialHome(location, home);
            });
            details.add(upgradeRequirements);
            if (money < upgradeCost) {
                details.add(new Label(String.format("You need $%,d more to upgrade.",
                        upgradeCost - money)));
            }
            details.add(upgradeButton);
        }

        householdPopup.getChildren().setAll(details);
        showDetailsPopup(location, "Household details shown");
    }

    private String getUpgradeRequirementsText(Map<Point, structureColors> grid, Point location,
                                              structureColors target) {
        List<String> unmetRequirements = new ArrayList<>();
        if (!zoneSimulation.hasPowerCoverage(grid, location)) {
            unmetRequirements.add("power coverage");
        }
        if (!zoneSimulation.hasWaterCoverage(grid, location)) {
            unmetRequirements.add("water coverage");
        }

        int safety = zoneSimulation.calculateSafetyScore(grid, location);
        int health = zoneSimulation.calculateHealthScore(grid, location);
        int fireSafety = zoneSimulation.calculateFireSafetyScore(grid, location);
        int requiredSafety = getHouseSafetyRequirement(target);
        int requiredHealth = getHouseHealthRequirement(target);
        int requiredFireSafety = getHouseFireRequirement(target);
        if (safety < requiredSafety) {
            unmetRequirements.add(String.format("safety %d%%/%d%%", safety, requiredSafety));
        }
        if (health < requiredHealth) {
            unmetRequirements.add(String.format("health %d%%/%d%%", health, requiredHealth));
        }
        if (fireSafety < requiredFireSafety) {
            unmetRequirements.add(String.format("fire safety %d%%/%d%%",
                    fireSafety, requiredFireSafety));
        }

        int projectedUnemployment = zoneSimulation.calculateProjectedUnemploymentAfterUpgrade(
                grid, location);
        if (projectedUnemployment > ZoneSimulation.MAX_UNEMPLOYED_RESIDENTS) {
            unmetRequirements.add(String.format("projected unemployment %d/%d",
                    projectedUnemployment, ZoneSimulation.MAX_UNEMPLOYED_RESIDENTS));
        }
        return unmetRequirements.isEmpty()
                ? "Upgrade requirements met: power, water, safety, health, fire safety, and jobs."
                : "Upgrade needs: " + String.join(", ", unmetRequirements) + ".";
    }

    private String getResidentialHomeName(structureColors home) {
        return switch (home) {
            case MEDIUM_RESIDENTIAL_HOME, TOWNHOUSE -> "Townhome";
            case HIGH_RESIDENTIAL_HOME, APARTMENT -> "Apartment";
            default -> "House";
        };
    }

    private void upgradeResidentialHome(Point location, structureColors currentHome) {
        Map<Point, structureColors> grid = gridController.getGrid();
        structureColors upgradeTarget = zoneSimulation.getResidentialUpgradeTarget(currentHome);
        if (grid.get(location) != currentHome || upgradeTarget == null) {
            statusLabel.setText("This home can no longer be upgraded");
            return;
        }

        int upgradeCost = zoneSimulation.getResidentialUpgradeCost(currentHome,
                biomeAt(location.getX(), location.getY()));
        if (!zoneSimulation.meetsResidentialUpgradeRequirements(grid, location)) {
            statusLabel.setText("This home does not meet the upgrade requirements");
            showHouseholdPopup(location, currentHome);
            return;
        }
        if (money < upgradeCost) {
            statusLabel.setText(String.format("Not enough money to upgrade ($%,d needed)",
                    upgradeCost));
            showHouseholdPopup(location, currentHome);
            return;
        }

        money -= upgradeCost;
        grid.put(location, upgradeTarget);
        drawStructureTile(location.getX(), location.getY(), upgradeTarget,
                canvas.getGraphicsContext2D());
        updateMoneyLabel();
        updateCityStatusLabels();
        showHouseholdPopup(location, upgradeTarget);
        statusLabel.setText(String.format("Home upgraded to %s for $%,d",
                getResidentialHomeName(upgradeTarget), upgradeCost));
    }

    private void showBusinessPopup(Point location, structureColors business) {
        Map<Point, structureColors> grid = gridController.getGrid();
        boolean industrial = business == structureColors.INDUSTRIAL
                || business == structureColors.INDUSTRIAL_ZONE
                || business == structureColors.INDUSTRIAL_BUSINESS;
        boolean developed = business.isDevelopedZone()
                || business == structureColors.INDUSTRIAL
                || business == structureColors.COMMERCIAL;
        boolean productive = developed && zoneSimulation.isProductive(grid, location);
        double income = zoneSimulation.calculateDailyIncomeAt(grid, location);
        int jobs = productive ? ZoneSimulation.JOBS_PER_BUSINESS : 0;
        String businessType = industrial ? "Industrial" : "Commercial";
        String status = !developed ? "Zoned; waiting for development."
                : productive ? "Productive" : "Inactive: needs power and water.";

        householdPopup.getChildren().setAll(
                new Label(businessType + (developed ? " business" : " zone")),
                new Label(business.getDescription()),
                new Label(business.getServiceEffect()),
                new Label("Status: " + status),
                new Label(String.format("Income: $%.2f per in-game day", income)),
                new Label("Available jobs: " + jobs));
        showDetailsPopup(location, businessType + " details shown");
    }

    private boolean isIndustrialOrCommercialTile(structureColors structure) {
        return structure == structureColors.INDUSTRIAL
                || structure == structureColors.INDUSTRIAL_ZONE
                || structure == structureColors.INDUSTRIAL_BUSINESS
                || structure == structureColors.COMMERCIAL
                || structure == structureColors.COMMERCIAL_ZONE
                || structure == structureColors.COMMERCIAL_BUSINESS;
    }

    private void showDetailsPopup(Point location, String status) {
        householdPopup.applyCss();
        householdPopup.autosize();
        double popupWidth = householdPopup.prefWidth(-1);
        double popupHeight = householdPopup.prefHeight(popupWidth);
        double x = location.getX() * TILE_SIZE + TILE_SIZE;
        double y = location.getY() * TILE_SIZE - popupHeight / 2.0;
        if (x + popupWidth > canvas.getWidth()) {
            x = location.getX() * TILE_SIZE - popupWidth;
        }
        householdPopup.setLayoutX(Math.max(0, Math.min(x,
                canvas.getWidth() - popupWidth)));
        householdPopup.setLayoutY(Math.max(0, Math.min(y,
                canvas.getHeight() - popupHeight)));
        householdPopup.setVisible(true);
        statusLabel.setText(status);
    }

    private int getHouseSafetyRequirement(structureColors home) {
        return switch (home) {
            case TOWNHOUSE, MEDIUM_RESIDENTIAL_HOME -> 40;
            case APARTMENT, HIGH_RESIDENTIAL_HOME -> 70;
            default -> 0;
        };
    }

    private int getHouseHealthRequirement(structureColors home) {
        return switch (home) {
            case TOWNHOUSE, MEDIUM_RESIDENTIAL_HOME -> 20;
            case APARTMENT, HIGH_RESIDENTIAL_HOME -> 35;
            default -> 0;
        };
    }

    private int getHouseFireRequirement(structureColors home) {
        return switch (home) {
            case TOWNHOUSE, MEDIUM_RESIDENTIAL_HOME -> 35;
            case APARTMENT, HIGH_RESIDENTIAL_HOME -> 40;
            default -> 0;
        };
    }

    private String requirementStatus(int score, int required) {
        if (required == 0) {
            return "no minimum";
        }
        return score >= required ? String.format("requirement met (%d%% needed)", required)
                : String.format("needs %d%%", required);
    }

    private void hideHouseholdPopup() {
        householdPopup.setVisible(false);
    }

    private void drawZonePreview(int tileX, int tileY, structureColors zone) {
        GraphicsContext gc = interactionCanvas.getGraphicsContext2D();
        gc.clearRect(0, 0, interactionCanvas.getWidth(), interactionCanvas.getHeight());
        int minimumX = Math.min(previewStartX, tileX);
        int maximumX = Math.max(previewStartX, tileX);
        int minimumY = Math.min(previewStartY, tileY);
        int maximumY = Math.max(previewStartY, tileY);
        int color = zone.getHexColor();
        gc.setFill(Color.rgb((color >> 16) & 0xff, (color >> 8) & 0xff,
                color & 0xff, 0.4));
        for (int x = minimumX; x <= maximumX; x++) {
            for (int y = minimumY; y <= maximumY; y++) {
                gc.fillRect(x * TILE_SIZE, y * TILE_SIZE, TILE_SIZE, TILE_SIZE);
            }
        }
        gc.setStroke(Color.rgb(255, 235, 80, 0.95));
        gc.setLineWidth(2);
        gc.strokeRect(minimumX * TILE_SIZE + 1, minimumY * TILE_SIZE + 1,
                (maximumX - minimumX + 1) * TILE_SIZE - 2,
                (maximumY - minimumY + 1) * TILE_SIZE - 2);
    }

    private void drawRoadPreview(int tileX, int tileY) {
        GraphicsContext gc = interactionCanvas.getGraphicsContext2D();
        gc.clearRect(0, 0, interactionCanvas.getWidth(), interactionCanvas.getHeight());
        forEachLineTile(previewStartX, previewStartY, tileX, tileY, (x, y) -> {
            gc.setFill(Color.rgb(220, 220, 220, 0.6));
            gc.fillRect(x * TILE_SIZE, y * TILE_SIZE, TILE_SIZE, TILE_SIZE);
            gc.setStroke(Color.rgb(255, 235, 80, 0.95));
            gc.setLineWidth(1.5);
            gc.strokeRect(x * TILE_SIZE + 1, y * TILE_SIZE + 1,
                    TILE_SIZE - 2, TILE_SIZE - 2);
        });
    }

    private void cancelPlacementPreview() {
        roadPreviewActive = false;
        zonePreviewActive = false;
        interactionCanvas.getGraphicsContext2D().clearRect(
                0, 0, interactionCanvas.getWidth(), interactionCanvas.getHeight());
    }

    private boolean placeRoad(int tileX, int tileY) {
        return buildTile(tileX, tileY, structureColors.ROAD,
                canvas.getGraphicsContext2D(), false);
    }

    private int drawRoadLine(int x0, int y0, int x1, int y1) {
        int[] roadsBuilt = {0};
        forEachLineTile(x0, y0, x1, y1, (x, y) -> {
            if (placeRoad(x, y)) {
                roadsBuilt[0]++;
            }
        });
        return roadsBuilt[0];
    }

    private void forEachLineTile(int x0, int y0, int x1, int y1,
                                 BiConsumer<Integer, Integer> action) {
        int dx = Math.abs(x1 - x0);
        int sx = x0 < x1 ? 1 : -1;
        int dy = -Math.abs(y1 - y0);
        int sy = y0 < y1 ? 1 : -1;
        int error = dx + dy;

        while (true) {
            action.accept(x0, y0);
            if (x0 == x1 && y0 == y1) {
                break;
            }
            int twiceError = 2 * error;
            if (twiceError >= dy) {
                error += dy;
                x0 += sx;
            }
            if (twiceError <= dx) {
                error += dx;
                y0 += sy;
            }
        }
    }
    
    private structureColors getStructureEnum(String structureName){
        // TODO: fix and add on
        switch(structureName){
            case "Low Density Residential":
                return structureColors.LOW_RESIDENTIAL_ZONE;
            case "Medium Density Townhomes":
            case "Medium Density Residential":
                return structureColors.MEDIUM_RESIDENTIAL_ZONE;
            case "High Density Apartments":
            case "High Density Residential":
                return structureColors.HIGH_RESIDENTIAL_ZONE;
            case "Park":
                return structureColors.PARK;   
            case "Store":
                return structureColors.STORE;
            case "Road":
                return structureColors.ROAD;
            case "Power Plant":
                return structureColors.POWERPLANT;
            case "Water Tower":
                return structureColors.WATERTOWER;
            case "School":
                return structureColors.SCHOOL;
            case "Hospital":
                return structureColors.HOSPITAL;
            case "Police Station":
                return structureColors.POPOSTATION;
            case "Fire Station":
                return structureColors.FIRESTATION;
            case "Transit Stop":
                return structureColors.BUSSTOP;
            case "Library":
                return structureColors.LIBRARY;
            case "Stadium":
                return structureColors.STADIUM;
            case "Demolish":
                return structureColors.BLACK;
            case "Light Industrial":
            case "Heavy Industrial":
                return structureColors.INDUSTRIAL_ZONE;
            case "Local Commercial":
            case "Retail Commercial":
                return structureColors.COMMERCIAL_ZONE;
            default:
                return structureColors.BLACK;
            /*
             * "Road", "Store", "Park", "Power Plant", "Water Tower", "School",
            "Hospital", "Police Station", "Fire Station", "Transit Stop",
            "Library", "Stadium"
             */
        }
    }

    private void drawChunkGrid(GraphicsContext gc, Chunk[][] chunkGrid,
                               double canvasWidth, double canvasHeight) {
        for (int chunkY = 0; chunkY < chunkGrid.length; chunkY++) {
            for (int chunkX = 0; chunkX < chunkGrid[chunkY].length; chunkX++) {
                Chunk chunk = chunkGrid[chunkY][chunkX];

                for (int localY = 0; localY < Chunk.SIZE; localY++) {
                    double pixelY =
                            (chunkY * Chunk.SIZE + localY) * TILE_SIZE;

                    for (int localX = 0; localX < Chunk.SIZE; localX++) {
                        double pixelX =
                                (chunkX * Chunk.SIZE + localX) * TILE_SIZE;
                        Biome biome = chunk.getBiome(localX, localY);
                        int tileX = chunkX * Chunk.SIZE + localX;
                        int tileY = chunkY * Chunk.SIZE + localY;
                        drawBiomeTile(gc, biome, pixelX, pixelY, tileX, tileY);
                    }
                }
            }
        }

        gc.setStroke(Color.rgb(30, 30, 30, 0.35));
        gc.setLineWidth(0.5);
        for (int tileX = 0; tileX <= canvasWidth / TILE_SIZE; tileX++) {
            double x = tileX * TILE_SIZE;
            gc.strokeLine(x, 0, x, canvasHeight);
        }
        for (int tileY = 0; tileY <= canvasHeight / TILE_SIZE; tileY++) {
            double y = tileY * TILE_SIZE;
            gc.strokeLine(0, y, canvasWidth, y);
        }
    }

    private void drawBiomeTile(GraphicsContext gc, Biome biome, double x, double y,
                               int tileX, int tileY) {
        gc.setFill(BIOME_COLORS.get(biome));
        gc.fillRect(x, y, TILE_SIZE, TILE_SIZE);
        long seed = tileX * 73856093L ^ tileY * 19349663L;
        double detailX = x + 2 + Math.floorMod(seed, 10);
        double detailY = y + 2 + Math.floorMod(seed >>> 7, 10);

        switch (biome) {
            case OCEAN -> {
                gc.setStroke(Color.rgb(180, 226, 239, 0.6));
                gc.setLineWidth(1);
                gc.strokeLine(x + 2, detailY, x + 7, detailY);
                gc.strokeLine(x + 9, detailY + 4, x + 14, detailY + 4);
            }
            case BEACH -> {
                gc.setFill(Color.rgb(193, 157, 71, 0.65));
                gc.fillOval(detailX, detailY, 2, 2);
                gc.fillOval(x + 11 - Math.floorMod(seed >>> 5, 5),
                        y + 3 + Math.floorMod(seed >>> 11, 8), 1.5, 1.5);
            }
            case PLAINS -> {
                gc.setStroke(Color.rgb(39, 133, 76, 0.7));
                gc.setLineWidth(1);
                gc.strokeLine(detailX, detailY + 3, detailX + 1, detailY);
                gc.strokeLine(detailX + 2, detailY + 3, detailX + 3, detailY + 1);
            }
            case FOREST -> {
                gc.setFill(Color.rgb(53, 128, 69, 0.75));
                gc.fillOval(detailX - 2, detailY - 1, 5, 4);
                gc.fillOval(detailX + 4, detailY + 4, 4, 4);
                gc.setFill(Color.rgb(108, 163, 83, 0.65));
                gc.fillOval(detailX - 1, detailY, 2, 2);
            }
        }
    }

    private VBox createBottomPanel() {
        buildTabButton = createTabButton("Build");
        zoneTabButton = createTabButton("Zone");
        infoTabButton = createTabButton("Info");
        Button tutorialButton = new Button("Tutorial");
        tutorialButton.getStyleClass().addAll("tab-button", "tutorial-tab-button");
        tutorialButton.setOnAction(event -> startTutorial());
        HBox tabs = new HBox(buildTabButton, zoneTabButton, infoTabButton, tutorialButton);
        tabs.getStyleClass().add("tabs");

        optionsSection.getChildren().addAll(tabs, createBuildOptions());
        optionsSection.getStyleClass().add("options-section");
        VBox.setVgrow(optionsSection.getChildren().get(1), Priority.ALWAYS);

        buildTabButton.setOnAction(event -> selectTab(buildTabButton, createBuildOptions()));
        zoneTabButton.setOnAction(event -> selectTab(zoneTabButton, createZoneOptions()));
        infoTabButton.setOnAction(event -> selectTab(infoTabButton, createTabInfo()));

        informationPanel = createInformationPanel();
        HBox content = new HBox(optionsSection, informationPanel);
        content.getStyleClass().add("bottom-content");
        HBox.setHgrow(optionsSection, Priority.ALWAYS);
        HBox.setHgrow(informationPanel, Priority.ALWAYS);

        VBox bottomPanel = new VBox(content, createStatusBar());
        bottomPanel.getStyleClass().add("bottom-panel");
        VBox.setVgrow(content, Priority.ALWAYS);
        return bottomPanel;
    }

    private Button createTabButton(String text) {
        Button button = new Button(text);
        button.getStyleClass().add("tab-button");
        if ("Build".equals(text)) {
            button.getStyleClass().add("selected");
        }
        return button;
    }

    private void selectTab(Button selectedTab, javafx.scene.Node content) {
        for (javafx.scene.Node node : selectedTab.getParent().getChildrenUnmodifiable()) {
            node.getStyleClass().remove("selected");
        }
        selectedTab.getStyleClass().add("selected");
        optionsSection.getChildren().set(1, content);
        VBox.setVgrow(content, Priority.ALWAYS);
    }

    private ScrollPane createBuildOptions() {
        buildOptionButtons.clear();
        GridPane optionGrid = new GridPane();
        optionGrid.getStyleClass().add("option-grid");
        optionGrid.setHgap(0);
        optionGrid.setVgap(0);
        optionGrid.setMaxWidth(Double.MAX_VALUE);
        for (int column = 0; column < 4; column++) {
            ColumnConstraints constraints = new ColumnConstraints();
            constraints.setPercentWidth(25);
            constraints.setHgrow(Priority.ALWAYS);
            optionGrid.getColumnConstraints().add(constraints);
        }

        for (int index = 0; index < BUILD_OPTIONS.size(); index++) {
            String option = BUILD_OPTIONS.get(index);
            Button optionButton = createOptionButton(option);
            buildOptionButtons.put(option, optionButton);
            optionGrid.add(optionButton, index % 4, index / 4);
            GridPane.setHgrow(optionButton, Priority.ALWAYS);
        }

        return createOptionsScrollPane(optionGrid);
    }

    private VBox createZoneOptions() {
        VBox zoneOptions = new VBox(10);
        zoneOptions.getStyleClass().add("menu-content");
        ObservableList<String> items = FXCollections.observableArrayList(
            "Residential", "Industrial", "Commercial"
        );
        ComboBox<String> zoneType = new ComboBox<>(items);
        zoneTypeSelector = zoneType;
        GridPane top = new GridPane();
        Label zoneTypeLabel = createMenuHeading("Type:");
        top.add(zoneTypeLabel, 0, 0);
        top.add(zoneType, 1, 0);
        zoneType.setValue("Residential");
        
        zoneOptions.getChildren().add(top);
        VBox container = new VBox();
        container.getChildren().add(createMenuButton("Low Density Residential"));
        container.getChildren().add(createMenuButton("Medium Density Townhomes"));
        container.getChildren().add(createMenuButton("High Density Apartments"));
        zoneOptions.getChildren().add(container);
        zoneType.setValue("Residential");
        zoneType.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                container.getChildren().clear();
            }
            if ("Residential".equals(newVal)){
                container.getChildren().add(createMenuButton("Low Density Residential"));
                container.getChildren().add(createMenuButton("Medium Density Townhomes"));
                container.getChildren().add(createMenuButton("High Density Apartments"));
            }
            else if ("Industrial".equals(newVal)){
                container.getChildren().add(createMenuButton("Light Industrial"));
                container.getChildren().add(createMenuButton("Heavy Industrial"));
            }
            else if ("Commercial".equals(newVal)){
                container.getChildren().add(createMenuButton("Local Commercial"));
                container.getChildren().add(createMenuButton("Retail Commercial"));
            }
        
        });

        ScrollPane scrollPane = new ScrollPane(zoneOptions);
        scrollPane.getStyleClass().add("options-scroll");
        scrollPane.setFitToWidth(true);
        scrollPane.setPannable(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        return wrapContent(scrollPane);
    }

    private VBox createTabInfo() {
        VBox info = new VBox(12,
                createMenuHeading("Information"),
                new Label("Choose Build to place city services."),
                new Label("Choose Zone to set residential, industrial, or commercial areas."),
                new Label("More city-building options will be added here."));
        info.getStyleClass().add("menu-content");
        for (javafx.scene.Node node : info.getChildren()) {
            if (node instanceof Label label) {
                label.setWrapText(true);
            }
        }
        return info;
    }

    private ScrollPane createOptionsScrollPane(GridPane optionGrid) {
        ScrollPane optionsPanel = new ScrollPane(optionGrid);
        optionsPanel.getStyleClass().add("options-scroll");
        optionsPanel.setFitToWidth(true);
        optionsPanel.setPannable(true);
        optionsPanel.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        optionsPanel.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        return optionsPanel;
    }

    private VBox wrapContent(javafx.scene.Node content) {
        VBox wrapper = new VBox(content);
        VBox.setVgrow(content, Priority.ALWAYS);
        return wrapper;
    }

    private Label createMenuHeading(String text) {
        Label heading = new Label(text);
        heading.getStyleClass().add("menu-heading");
        return heading;
    }

    private Button createMenuButton(String text) {
        return createOptionButton(text);
    }

    private Button createOptionButton(String text) {
        structureColors structure = getStructureEnum(text);
        String buttonText = "Demolish".equals(text)
                ? "Demolish\nRefund 80%"
                : structure == structureColors.BLACK
                ? text
                : String.format("%s\n$%,d", text, structure.getDefaultCost());
        Button button = new Button(buttonText);
        button.getStyleClass().add("option-button");
        button.setMaxWidth(Double.MAX_VALUE);
        button.setPrefHeight(62);
        button.setOnAction(event -> {
            cancelPlacementPreview();
            selectedOption.setText(text);
            updateSelectedStructureInfo();
            statusLabel.setText(text + " selected");
        });
        return button;
    }

    private ScrollPane createInformationPanel() {
        Label heading = new Label("Information");
        heading.getStyleClass().add("information-heading");

        statusLabel.getStyleClass().add("information-status");
        statusLabel.setWrapText(true);
        selectedDescriptionLabel.getStyleClass().add("information-description");
        selectedDescriptionLabel.setWrapText(true);
        selectedEffectLabel.getStyleClass().add("information-effect");
        selectedEffectLabel.setWrapText(true);
        selectedCoverageLabel.getStyleClass().add("information-coverage");
        selectedCoverageLabel.setWrapText(true);
        selectedOption.setWrapText(true);
        selectedCostLabel.setWrapText(true);

        VBox information = new VBox(8,
                heading, statusLabel, selectedDescriptionLabel, selectedEffectLabel,
                selectedCoverageLabel, selectedOption, selectedCostLabel);
        information.getStyleClass().add("information-panel");
        information.setPadding(new Insets(14, 20, 14, 20));
        information.setFillWidth(true);

        ScrollPane informationScrollPane = new ScrollPane(information);
        informationScrollPane.getStyleClass().add("information-scroll");
        informationScrollPane.setFitToWidth(true);
        informationScrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        informationScrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        informationScrollPane.setPannable(true);
        informationScrollPane.setMinWidth(280);
        informationScrollPane.setPrefWidth(360);
        HBox.setHgrow(informationScrollPane, Priority.ALWAYS);
        return informationScrollPane;
    }

    private HBox createStatusBar() {
        updateCityStatusLabels();
        timeLabel.setText("| " + gameClock.getDisplayTime());
        moneyLabel.setMinWidth(Region.USE_PREF_SIZE);
        slowerSpeedButton = new Button("◀ 0.5×");
        slowerSpeedButton.getStyleClass().add("clock-button");
        slowerSpeedButton.setAccessibleText("Set simulation speed to half speed");
        slowerSpeedButton.setOnAction(event -> {
            gameClock.setSpeed(gameClock.getSpeed() == 0.5 ? 1.0 : 0.5);
            updateSpeedButtons();
        });
        pauseButton = new Button("Ⅱ");
        pauseButton.getStyleClass().add("clock-button");
        pauseButton.setOnAction(event -> {
            userPaused = !userPaused;
            updateClockPausedState();
        });
        updatePauseButton();
        fasterSpeedButton = new Button("2× ▶");
        fasterSpeedButton.getStyleClass().add("clock-button");
        fasterSpeedButton.setAccessibleText("Set simulation speed to double speed");
        fasterSpeedButton.setOnAction(event -> {
            gameClock.setSpeed(gameClock.getSpeed() == 2.0 ? 1.0 : 2.0);
            updateSpeedButtons();
        });
        updateSpeedButtons();
        nerdInfoLabel.setVisible(false);
        nerdInfoLabel.setManaged(false);
        nerdInfoLabel.getStyleClass().add("nerd-info");
        Region spacer = new Region();
        HBox statusBar = new HBox(populationLabel, jobsLabel,
                timeLabel, slowerSpeedButton, pauseButton, fasterSpeedButton,
                nerdInfoLabel, spacer, moneyLabel);
        statusBar.getStyleClass().add("status-bar");
        statusBar.setAlignment(Pos.CENTER_LEFT);
        statusBar.setSpacing(6);
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Map<Labeled, Font> baseFonts = new IdentityHashMap<>();
        statusBar.widthProperty().addListener((observable, oldWidth, newWidth) ->
                Platform.runLater(() -> fitStatusBarText(statusBar, baseFonts)));
        statusBar.sceneProperty().addListener((observable, oldScene, newScene) -> {
            if (newScene != null) {
                Platform.runLater(() -> fitStatusBarText(statusBar, baseFonts));
            }
        });
        for (javafx.scene.Node child : statusBar.getChildren()) {
            if (child instanceof Labeled labeled) {
                labeled.textProperty().addListener((observable, oldText, newText) ->
                        Platform.runLater(() -> fitStatusBarText(statusBar, baseFonts)));
            }
        }
        return statusBar;
    }

    private void fitStatusBarText(HBox statusBar, Map<Labeled, Font> baseFonts) {
        if (statusBar.getScene() == null || statusBar.getWidth() <= 0) {
            return;
        }

        statusBar.applyCss();
        for (javafx.scene.Node child : statusBar.getChildren()) {
            if (child instanceof Labeled labeled) {
                baseFonts.putIfAbsent(labeled, labeled.getFont());
            }
        }
        if (baseFonts.isEmpty()) {
            return;
        }

        double availableWidth = statusBar.getWidth();
        double fittingScale = 0.1;
        double oversizedScale = 1.0;
        applyStatusBarFontScale(baseFonts, oversizedScale);
        statusBar.applyCss();
        if (statusBar.prefWidth(-1) <= availableWidth) {
            return;
        }

        for (int attempt = 0; attempt < 12; attempt++) {
            double scale = (fittingScale + oversizedScale) / 2;
            applyStatusBarFontScale(baseFonts, scale);
            statusBar.applyCss();
            if (statusBar.prefWidth(-1) <= availableWidth) {
                fittingScale = scale;
            } else {
                oversizedScale = scale;
            }
        }
        applyStatusBarFontScale(baseFonts, fittingScale);
    }

    private void applyStatusBarFontScale(Map<Labeled, Font> baseFonts, double scale) {
        for (Map.Entry<Labeled, Font> entry : baseFonts.entrySet()) {
            Font baseFont = entry.getValue();
            entry.getKey().setFont(Font.font(
                    baseFont.getFamily(), baseFont.getSize() * scale));
        }
    }
}
