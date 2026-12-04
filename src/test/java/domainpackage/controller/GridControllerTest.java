package domainpackage.controller;

import domainpackage.model.structure.structureColors;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class GridControllerTest {
    @Test
    public void removeTileReturnsAndRemovesPlacedStructure() {
        Map<Point, structureColors> grid = new HashMap<>();
        Point location = new Point(3, 5);
        grid.put(location, structureColors.STORE);
        GridController controller = new GridController(grid);

        assertEquals(structureColors.STORE, controller.removeTile(3, 5));
        assertNull(grid.get(location));
        assertNull(controller.removeTile(3, 5));
    }

    @Test
    public void roadCanBeRemovedAndLeavesAnEmptyTile() {
        GridController controller = new GridController();
        Point location = new Point(3, 5);
        controller.createTile(location.getX(), location.getY(), structureColors.ROAD, false);

        assertEquals(structureColors.ROAD,
                controller.removeTile(location.getX(), location.getY()));
        assertNull(controller.getGrid().get(location));
    }

    @Test
    public void zoneCanBePlacedWithoutRoadAccessButHomesNeedRoadAccess() {
        GridController controller = new GridController();

        assertTrue(controller.createTile(3, 5,
                structureColors.LOW_RESIDENTIAL_ZONE, false));
        assertFalse(controller.createTile(3, 5,
                structureColors.LOW_RESIDENTIAL_HOME, true));

        controller.createTile(4, 5, structureColors.ROAD, false);
        assertTrue(controller.createTile(3, 5,
                structureColors.LOW_RESIDENTIAL_HOME, true));
    }
}