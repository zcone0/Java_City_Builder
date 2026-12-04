package domainpackage.model.engine;

import domainpackage.controller.Point;
import domainpackage.model.structure.structureColors;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class ZoneSimulationTest {
    @Test
    public void zonesDevelopAfterTwoGameDaysWhenRoadAccessExists() {
        Map<Point, structureColors> grid = new HashMap<>();
        Map<Point, Long> startMinutes = new HashMap<>();
        Point home = new Point(2, 3);
        grid.put(new Point(1, 3), structureColors.ROAD);
        grid.put(home, structureColors.LOW_RESIDENTIAL_ZONE);
        startMinutes.put(home, 0L);
        ZoneSimulation simulation = new ZoneSimulation();

        assertEquals(0, simulation.developMatureZones(grid, startMinutes,
                ZoneSimulation.DEVELOPMENT_INTERVAL_MINUTES - 1));
        assertEquals(structureColors.LOW_RESIDENTIAL_ZONE, grid.get(home));
        assertEquals(1, simulation.developMatureZones(grid, startMinutes,
                ZoneSimulation.DEVELOPMENT_INTERVAL_MINUTES));
        assertEquals(structureColors.LOW_RESIDENTIAL_HOME, grid.get(home));
        assertFalse(startMinutes.containsKey(home));
    }

    @Test
    public void zonesWaitForRoadAndDevelopWhenAccessIsAdded() {
        Map<Point, structureColors> grid = new HashMap<>();
        Map<Point, Long> startMinutes = new HashMap<>();
        Point business = new Point(2, 3);
        grid.put(business, structureColors.COMMERCIAL_ZONE);
        startMinutes.put(business, 0L);
        ZoneSimulation simulation = new ZoneSimulation();

        assertEquals(0, simulation.developMatureZones(grid, startMinutes,
                ZoneSimulation.DEVELOPMENT_INTERVAL_MINUTES));
        grid.put(new Point(1, 3), structureColors.ROAD);
        assertEquals(1, simulation.developMatureZones(grid, startMinutes,
                ZoneSimulation.DEVELOPMENT_INTERVAL_MINUTES));
        assertEquals(structureColors.COMMERCIAL_BUSINESS, grid.get(business));
    }

    @Test
    public void zoneTilesDevelopAtStaggeredIntervals() {
        Map<Point, structureColors> grid = new HashMap<>();
        Map<Point, Long> startMinutes = new HashMap<>();
        Point firstHome = new Point(1, 0);
        Point secondHome = new Point(2, 0);
        grid.put(new Point(0, 0), structureColors.ROAD);
        grid.put(new Point(0, -1), structureColors.POWERPLANT);
        grid.put(new Point(0, -2), structureColors.WATERTOWER);
        grid.put(new Point(3, 0), structureColors.ROAD);
        grid.put(new Point(2, 2), structureColors.POPOSTATION);
        grid.put(new Point(2, 1), structureColors.HOSPITAL);
        grid.put(new Point(3, 1), structureColors.FIRESTATION);
        grid.put(firstHome, structureColors.LOW_RESIDENTIAL_ZONE);
        grid.put(secondHome, structureColors.HIGH_RESIDENTIAL_ZONE);
        startMinutes.put(firstHome, 0L);
        startMinutes.put(secondHome, ZoneSimulation.DEVELOPMENT_INTERVAL_MINUTES);
        ZoneSimulation simulation = new ZoneSimulation();

        assertEquals(1, simulation.developMatureZones(grid, startMinutes,
                ZoneSimulation.DEVELOPMENT_INTERVAL_MINUTES));
        assertEquals(structureColors.LOW_RESIDENTIAL_HOME, grid.get(firstHome));
        assertEquals(structureColors.HIGH_RESIDENTIAL_ZONE, grid.get(secondHome));
        assertEquals(1, simulation.developMatureZones(grid, startMinutes,
                2 * ZoneSimulation.DEVELOPMENT_INTERVAL_MINUTES));
        assertEquals(structureColors.HIGH_RESIDENTIAL_HOME, grid.get(secondHome));
    }

    @Test
    public void higherDensityAndBusinessesProduceDailyIncome() {
        Map<Point, structureColors> grid = new HashMap<>();
        grid.put(new Point(-1, 0), structureColors.POWERPLANT);
        grid.put(new Point(-1, 1), structureColors.WATERTOWER);
        grid.put(new Point(0, 0), structureColors.LOW_RESIDENTIAL_HOME);
        grid.put(new Point(1, 0), structureColors.MEDIUM_RESIDENTIAL_HOME);
        grid.put(new Point(2, 0), structureColors.HIGH_RESIDENTIAL_HOME);
        grid.put(new Point(3, 0), structureColors.INDUSTRIAL_BUSINESS);
        grid.put(new Point(4, 0), structureColors.COMMERCIAL_BUSINESS);

        assertEquals(16, new ZoneSimulation().calculateDailyIncome(grid));
    }

    @Test
    public void undevelopedZonesDoNotProduceIncome() {
        Map<Point, structureColors> grid = new HashMap<>();
        grid.put(new Point(0, 0), structureColors.HIGH_RESIDENTIAL_ZONE);
        grid.put(new Point(1, 0), structureColors.INDUSTRIAL_ZONE);

        assertEquals(0, new ZoneSimulation().calculateDailyIncome(grid));
    }

    @Test
    public void populationAndAvailableJobsComeFromDevelopedBuildings() {
        Map<Point, structureColors> grid = new HashMap<>();
        grid.put(new Point(-1, 0), structureColors.POWERPLANT);
        grid.put(new Point(-1, 1), structureColors.WATERTOWER);
        grid.put(new Point(0, 0), structureColors.LOW_RESIDENTIAL_HOME);
        grid.put(new Point(1, 0), structureColors.MEDIUM_RESIDENTIAL_HOME);
        grid.put(new Point(2, 0), structureColors.HIGH_RESIDENTIAL_HOME);
        grid.put(new Point(3, 0), structureColors.INDUSTRIAL_BUSINESS);
        grid.put(new Point(4, 0), structureColors.INDUSTRIAL_ZONE);

        ZoneSimulation simulation = new ZoneSimulation();
        assertEquals(50, simulation.calculatePopulation(grid));
        assertEquals(10, simulation.calculateAvailableJobs(grid));
    }

    @Test
    public void safetyFallsOffWithDistanceAndControlsDenseHousingGrowth() {
        Map<Point, structureColors> grid = new HashMap<>();
        Map<Point, Long> startMinutes = new HashMap<>();
        Point highDensityZone = new Point(2, 0);
        grid.put(new Point(0, 0), structureColors.POWERPLANT);
        grid.put(new Point(0, 1), structureColors.WATERTOWER);
        grid.put(new Point(1, 0), structureColors.ROAD);
        grid.put(new Point(2, 1), structureColors.HOSPITAL);
        grid.put(new Point(3, 0), structureColors.FIRESTATION);
        grid.put(highDensityZone, structureColors.HIGH_RESIDENTIAL_ZONE);
        startMinutes.put(highDensityZone, 0L);
        ZoneSimulation simulation = new ZoneSimulation();

        assertEquals(0, simulation.calculateSafetyScore(grid, highDensityZone));
        assertEquals(0, simulation.developMatureZones(grid, startMinutes,
                ZoneSimulation.DEVELOPMENT_INTERVAL_MINUTES));

        grid.put(new Point(2, 2), structureColors.POPOSTATION);
        assertEquals(75, simulation.calculateSafetyScore(grid, highDensityZone));
        assertEquals(1, simulation.developMatureZones(grid, startMinutes,
                ZoneSimulation.DEVELOPMENT_INTERVAL_MINUTES));
        assertEquals(structureColors.HIGH_RESIDENTIAL_HOME, grid.get(highDensityZone));
    }

    @Test
    public void policeCoverageIsCircularAndLimitedToEightTiles() {
        Map<Point, structureColors> grid = new HashMap<>();
        Point station = new Point(0, 0);
        grid.put(station, structureColors.POPOSTATION);
        grid.put(new Point(0, 1), structureColors.POWERPLANT);
        grid.put(new Point(1, 1), structureColors.WATERTOWER);
        ZoneSimulation simulation = new ZoneSimulation();

        assertEquals(100, simulation.calculateSafetyScore(grid, station));
        assertEquals(50, simulation.calculateSafetyScore(grid, new Point(0, 4)));
        assertEquals(0, simulation.calculateSafetyScore(grid, new Point(8, 0)));
        assertEquals(0, simulation.calculateSafetyScore(grid, new Point(9, 0)));
    }

    @Test
    public void buildingsNeedPowerAndWaterToEarnIncomeOrProvideJobs() {
        Map<Point, structureColors> grid = new HashMap<>();
        grid.put(new Point(0, 0), structureColors.POWERPLANT);
        grid.put(new Point(0, 1), structureColors.WATERTOWER);
        grid.put(new Point(1, 0), structureColors.LOW_RESIDENTIAL_HOME);
        grid.put(new Point(1, 1), structureColors.INDUSTRIAL_BUSINESS);
        grid.put(new Point(40, 0), structureColors.LOW_RESIDENTIAL_HOME);
        grid.put(new Point(40, 1), structureColors.INDUSTRIAL_BUSINESS);

        ZoneSimulation simulation = new ZoneSimulation();
        assertEquals(4, simulation.calculateDailyIncome(grid));
        assertEquals(10, simulation.calculateAvailableJobs(grid));
    }

    @Test
    public void utilityCoverageUsesCircularTileRadiiAndProvidersOperateIndependently() {
        Map<Point, structureColors> grid = new HashMap<>();
        grid.put(new Point(0, 0), structureColors.POWERPLANT);
        grid.put(new Point(0, 1), structureColors.WATERTOWER);
        ZoneSimulation simulation = new ZoneSimulation();

        assertTrue(simulation.hasPowerCoverage(grid, new Point(25, 0)));
        assertFalse(simulation.hasPowerCoverage(grid, new Point(26, 0)));
        assertTrue(simulation.hasWaterCoverage(grid, new Point(16, 1)));
        assertFalse(simulation.hasWaterCoverage(grid, new Point(17, 1)));

        Map<Point, structureColors> isolatedProviders = new HashMap<>();
        Point powerPlant = new Point(0, 0);
        Point waterTower = new Point(40, 0);
        isolatedProviders.put(powerPlant, structureColors.POWERPLANT);
        isolatedProviders.put(waterTower, structureColors.WATERTOWER);
        assertTrue(simulation.isProductive(isolatedProviders, powerPlant));
        assertTrue(simulation.isProductive(isolatedProviders, waterTower));
    }

    @Test
    public void residentialGrowthRequiresHealthAndFireCoverageByDensity() {
        Map<Point, structureColors> grid = new HashMap<>();
        Map<Point, Long> startMinutes = new HashMap<>();
        grid.put(new Point(0, 0), structureColors.POWERPLANT);
        grid.put(new Point(15, 0), structureColors.WATERTOWER);

        Point mediumZone = new Point(3, 0);
        Point highZone = new Point(20, 0);
        grid.put(new Point(4, 0), structureColors.ROAD);
        grid.put(new Point(21, 0), structureColors.ROAD);
        grid.put(new Point(3, 1), structureColors.POPOSTATION);
        grid.put(new Point(20, 1), structureColors.POPOSTATION);
        grid.put(mediumZone, structureColors.MEDIUM_RESIDENTIAL_ZONE);
        grid.put(highZone, structureColors.HIGH_RESIDENTIAL_ZONE);
        startMinutes.put(mediumZone, 0L);
        startMinutes.put(highZone, 0L);

        ZoneSimulation simulation = new ZoneSimulation();
        assertEquals(0, simulation.developMatureZones(grid, startMinutes,
                ZoneSimulation.DEVELOPMENT_INTERVAL_MINUTES));

        grid.put(new Point(8, 0), structureColors.HOSPITAL);
        grid.put(new Point(7, 0), structureColors.FIRESTATION);
        assertEquals(1, simulation.developMatureZones(grid, startMinutes,
                ZoneSimulation.DEVELOPMENT_INTERVAL_MINUTES));
        assertEquals(structureColors.MEDIUM_RESIDENTIAL_HOME, grid.get(mediumZone));
        assertEquals(structureColors.HIGH_RESIDENTIAL_ZONE, grid.get(highZone));

        grid.put(new Point(24, 0), structureColors.HOSPITAL);
        grid.put(new Point(23, 0), structureColors.FIRESTATION);
        assertEquals(1, simulation.developMatureZones(grid, startMinutes,
                ZoneSimulation.DEVELOPMENT_INTERVAL_MINUTES));
        assertEquals(structureColors.HIGH_RESIDENTIAL_HOME, grid.get(highZone));
    }

    @Test
    public void parksAccelerateGrowthByTenPercentEach() {
        Map<Point, structureColors> grid = new HashMap<>();
        Map<Point, Long> startMinutes = new HashMap<>();
        grid.put(new Point(0, 0), structureColors.POWERPLANT);
        grid.put(new Point(0, 1), structureColors.WATERTOWER);
        grid.put(new Point(1, 0), structureColors.PARK);
        Point home = new Point(2, 0);
        grid.put(new Point(3, 0), structureColors.ROAD);
        grid.put(home, structureColors.LOW_RESIDENTIAL_ZONE);
        startMinutes.put(home, 0L);

        ZoneSimulation simulation = new ZoneSimulation();
        assertEquals(0, simulation.developMatureZones(grid, startMinutes, 2618));
        assertEquals(1, simulation.developMatureZones(grid, startMinutes, 2619));
    }

    @Test
    public void schoolsIncreaseNearbyIndustrialAndCommercialIncomeByTenPercent() {
        Map<Point, structureColors> grid = new HashMap<>();
        grid.put(new Point(0, 0), structureColors.POWERPLANT);
        grid.put(new Point(0, 1), structureColors.WATERTOWER);
        grid.put(new Point(1, 1), structureColors.SCHOOL);
        for (int x = 2; x < 7; x++) {
            grid.put(new Point(x, 0), structureColors.INDUSTRIAL_BUSINESS);
            grid.put(new Point(x, 1), structureColors.COMMERCIAL_BUSINESS);
        }

        ZoneSimulation simulation = new ZoneSimulation();
        assertEquals(2.2, simulation.calculateDailyIncomeAt(grid, new Point(2, 0)), 0.001);
        assertEquals(22, simulation.calculateDailyIncome(grid));
    }
}