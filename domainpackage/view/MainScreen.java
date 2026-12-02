package domainpackage.view;

import java.util.List;
import java.util.*;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.ComboBox;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.input.MouseButton;
import javafx.scene.paint.Color;
import domainpackage.model.engine.Biome;
import domainpackage.model.engine.Chunk;
import domainpackage.model.engine.MapGenerator;
import domainpackage.model.engine.NoiseGenerator;
import domainpackage.model.structure.structureColors;

import domainpackage.controller.GridController;
import domainpackage.controller.Point;

import java.util.EnumMap;
import java.util.Map;


public class MainScreen extends BorderPane {
    private static final int TILE_SIZE = 16;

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
            "Library", "Stadium");

    private final Label selectedOption = new Label("Nothing selected");
    private final Label statusLabel = new Label("Icon  |  Icon  |  Icon");
    private final VBox optionsSection = new VBox();
    private final ScrollPane gameScrollPane;
    private final Chunk[][] chunks;
    
    private Canvas canvas;
    private Canvas interactionCanvas;
    private boolean placingRoad;
    private int lastRoadTileX;
    private int lastRoadTileY;
    
    private MapGenerator mapGen;
    
    private GridController gridController;

    public MainScreen() {
        // when load save is clicked, use the diff map gen constructor
        this(new MapGenerator(), new HashMap<>());
    }
    public MainScreen(MapGenerator mapGen, Map<Point, structureColors> grid){
        this.mapGen = mapGen;
        chunks = mapGen.generateChunks();
        getStyleClass().add("main-screen");
        gridController = new GridController(grid);
        gameScrollPane = createPanableGrid();
        setCenter(gameScrollPane);
        setBottom(createBottomPanel());
        
        // draw hashmap grid from SaveData
        drawLoadedTiles(this.canvas.getGraphicsContext2D());
    }
    
    public MapGenerator getMapGenerator(){return mapGen;}
    
    public GridController getGridController(){return gridController;}
    
    private ScrollPane createPanableGrid(){
        ScrollPane grid = new ScrollPane();
        
        grid.setPannable(true);
        //grid.setPrefSize(300, 300);
        this.canvas = createCanvas();
        this.interactionCanvas = new Canvas(canvas.getWidth(), canvas.getHeight());
        StackPane mapLayer = new StackPane(canvas, interactionCanvas);
        grid.setContent(mapLayer);
        addCanvasInteractionHandlers();
        
        grid.setFitToWidth(true);
        grid.setFitToHeight(true);
        
        grid.getStyleClass().add("scroll-pane");
        
        return grid;
    }
    
    private void drawLoadedTiles(GraphicsContext gc){
        Map<Point, structureColors> grid = gridController.getGrid();
        for(Point i : grid.keySet()){
            buildTile(i.getX(), i.getY(), grid.get(i),  gc, true);
        }
    }
    
    private void buildTile(int tileX, int tileY, structureColors structEnum, GraphicsContext gc, boolean replace){
        if(gridController.createTile(tileX, tileY, structEnum, replace)){
            int structColor = structEnum.getHexColor();
            
            gc.setFill(Color.rgb((structColor >> 16) & 0xff, (structColor >> 8) & 0xff, structColor & 0xff));
            gc.fillRect(tileX*TILE_SIZE, tileY*TILE_SIZE, TILE_SIZE, TILE_SIZE);
        }
    }

    private Canvas createCanvas() {
        int chunksWide = chunks[0].length;
        int chunksHigh = chunks.length;
        int tilesWide = chunksWide * Chunk.SIZE;
        int tilesHigh = chunksHigh * Chunk.SIZE;
        Canvas canvas = new Canvas(
                tilesWide * TILE_SIZE,
                tilesHigh * TILE_SIZE
        );
        GraphicsContext gc = canvas.getGraphicsContext2D();

        drawChunkGrid(gc, chunks, canvas.getWidth(), canvas.getHeight());
    
        return canvas;
    }

    private void addCanvasInteractionHandlers() {
        interactionCanvas.setOnMouseMoved(event ->
                drawHoverHighlight(event.getX(), event.getY()));
        interactionCanvas.setOnMouseExited(event ->
                interactionCanvas.getGraphicsContext2D().clearRect(
                        0, 0, interactionCanvas.getWidth(), interactionCanvas.getHeight()));

        interactionCanvas.setOnMousePressed(event -> {
            if (event.isPrimaryButtonDown() && "Road".equals(selectedOption.getText())) {
                placingRoad = true;
                Point tile = tileAt(event.getX(), event.getY());
                lastRoadTileX = tile.getX();
                lastRoadTileY = tile.getY();
                placeRoad(tile.getX(), tile.getY());
                drawHoverHighlight(event.getX(), event.getY());
                event.consume();
            }
        });
        interactionCanvas.setOnMouseDragged(event -> {
            if (placingRoad && event.isPrimaryButtonDown()) {
                Point tile = tileAt(event.getX(), event.getY());
                drawRoadLine(lastRoadTileX, lastRoadTileY, tile.getX(), tile.getY());
                lastRoadTileX = tile.getX();
                lastRoadTileY = tile.getY();
                drawHoverHighlight(event.getX(), event.getY());
                event.consume();
            }
        });
        interactionCanvas.setOnMouseReleased(event -> {
            if (placingRoad) {
                placingRoad = false;
                event.consume();
            }
        });
        interactionCanvas.setOnMouseClicked(event -> {
            if (event.getButton() != MouseButton.PRIMARY || "Road".equals(selectedOption.getText())) {
                return;
            }

            Point tile = tileAt(event.getX(), event.getY());
            int tileX = tile.getX();
            int tileY = tile.getY();
            int chunkX = tileX / Chunk.SIZE;
            int chunkY = tileY / Chunk.SIZE;
            int localX = tileX % Chunk.SIZE;
            int localY = tileY % Chunk.SIZE;
            Biome biome = chunks[chunkY][chunkX].getBiome(localX, localY);
            Map<Point, structureColors> grid = gridController.getGrid();

            statusLabel.setText(String.format("| Tile: %d, %d  |  %s  |  %s",
                    tileX, tileY, biome, grid.get(tile)));
            if (biome.isBuildable()) {
                buildTile(tileX, tileY, getStructureEnum(selectedOption.getText()),
                        canvas.getGraphicsContext2D(), false);
            }
        });
    }

    private Point tileAt(double x, double y) {
        int tilesWide = (int) (canvas.getWidth() / TILE_SIZE);
        int tilesHigh = (int) (canvas.getHeight() / TILE_SIZE);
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

    private void placeRoad(int tileX, int tileY) {
        int chunkX = tileX / Chunk.SIZE;
        int chunkY = tileY / Chunk.SIZE;
        Biome biome = chunks[chunkY][chunkX].getBiome(tileX % Chunk.SIZE, tileY % Chunk.SIZE);
        if (biome.isBuildable()) {
            buildTile(tileX, tileY, structureColors.ROAD, canvas.getGraphicsContext2D(), false);
        }
    }

    private void drawRoadLine(int x0, int y0, int x1, int y1) {
        int dx = Math.abs(x1 - x0);
        int sx = x0 < x1 ? 1 : -1;
        int dy = -Math.abs(y1 - y0);
        int sy = y0 < y1 ? 1 : -1;
        int error = dx + dy;

        while (true) {
            placeRoad(x0, y0);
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
                return structureColors.HOUSE;
            case "Medium Density Residential":
                return structureColors.TOWNHOUSE;
            case "High Density Residential":
                return structureColors.APARTMENT;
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

                        gc.setFill(BIOME_COLORS.get(biome));
                        gc.fillRect(pixelX, pixelY, TILE_SIZE, TILE_SIZE);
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

    private VBox createBottomPanel() {
        Button buildTab = createTabButton("Build");
        Button zoneTab = createTabButton("Zone");
        Button infoTab = createTabButton("Info");
        HBox tabs = new HBox(buildTab, zoneTab, infoTab);
        tabs.getStyleClass().add("tabs");

        optionsSection.getChildren().addAll(tabs, createBuildOptions());
        optionsSection.getStyleClass().add("options-section");
        VBox.setVgrow(optionsSection.getChildren().get(1), Priority.ALWAYS);

        buildTab.setOnAction(event -> selectTab(buildTab, createBuildOptions()));
        zoneTab.setOnAction(event -> selectTab(zoneTab, createZoneOptions()));
        infoTab.setOnAction(event -> selectTab(infoTab, createTabInfo()));

        VBox informationPanel = createInformationPanel();
        HBox content = new HBox(optionsSection, informationPanel);
        content.getStyleClass().add("bottom-content");
        HBox.setHgrow(optionsSection, Priority.ALWAYS);
        HBox.setHgrow(informationPanel, Priority.SOMETIMES);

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
            Button optionButton = createOptionButton(BUILD_OPTIONS.get(index));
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
        ComboBox zoneType = new ComboBox(items);
        GridPane top = new GridPane();
        Label zoneTypeLabel = createMenuHeading("Type:");
        top.add(zoneTypeLabel, 0, 0);
        top.add(zoneType, 1, 0);
        zoneType.setValue("Residential");
        
        zoneOptions.getChildren().add(top);
        VBox container = new VBox();
        container.getChildren().add(createMenuButton("Low Density Residential"));
        container.getChildren().add(createMenuButton("Medium Density Residential"));
        container.getChildren().add(createMenuButton("High Density Residential"));
        zoneOptions.getChildren().add(container);
        zoneType.setValue("Residential");
        zoneType.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                container.getChildren().clear();
            }
            if (newVal == "Residential"){
                container.getChildren().add(createMenuButton("Low Density Residential"));
                container.getChildren().add(createMenuButton("Medium Density Residential"));
                container.getChildren().add(createMenuButton("High Density Residential"));
                zoneOptions.getChildren().add(container);
            }
            else if (newVal == "Industrial"){
                container.getChildren().add(createMenuButton("Light Industrial"));
                container.getChildren().add(createMenuButton("Heavy Industrial"));
                zoneOptions.getChildren().add(container);
            }
            else if (newVal == "Commercial"){
                container.getChildren().add(createMenuButton("Local Commercial"));
                container.getChildren().add(createMenuButton("Retail Commercial"));
                zoneOptions.getChildren().add(container);
            }
        
        });

        ScrollPane scrollPane = new ScrollPane(zoneOptions);
        scrollPane.getStyleClass().add("options-scroll");
        scrollPane.setFitToWidth(true);
        scrollPane.setPannable(true);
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
        Button button = new Button(text);
        button.getStyleClass().add("option-button");
        button.setMaxWidth(Double.MAX_VALUE);
        button.setPrefHeight(44);
        button.setOnAction(event -> {
            selectedOption.setText(text);
            statusLabel.setText(text + " selected");
        });
        return button;
    }

    private VBox createInformationPanel() {
        Label heading = new Label("Information");
        heading.getStyleClass().add("information-heading");

        Label description = new Label(
                "You have currently selected\nsomething and it can do something");
        description.getStyleClass().add("information-description");

        Label upkeep = new Label("Upkeep $1000/mo +25 Safety");
        upkeep.getStyleClass().add("information-upkeep");

        VBox information = new VBox(heading, description, selectedOption, upkeep);
        information.getStyleClass().add("information-panel");
        information.setPadding(new Insets(14, 20, 14, 20));
        return information;
    }

    private HBox createStatusBar() {
        Label population = new Label("|  Pop 100");
        Label day = new Label("|  Day 00 00:00");
        Label money = new Label("|  $0000");
        

        HBox statusBar = new HBox(statusLabel, population, day, money);
        statusBar.getStyleClass().add("status-bar");
        statusBar.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(statusLabel, Priority.ALWAYS);
        return statusBar;
    }
}
