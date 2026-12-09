package domainpackage.model.engine;

import domainpackage.controller.Point;
import domainpackage.model.structure.structureColors;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class ZoneSimulationTest {
    @Test
    public void zonesDevelopAfterOneGameDayWhenRoadAccessExists() {
        Map<Point, structureColors> grid = new HashMap<>();
        Map<Point, Long> startMinutes = new HashMap<>();
        Point home = new Point(2, 3);
        grid.put(new Point(1, 3), structureColors.ROAD);
        grid.put(home, structureColors.LOW_RESIDENTIAL_ZONE);
        startMinutes.put(home, 0L);
        ZoneSimulation simulation = new ZoneSimulation();

        assertEquals(24 * 60L, ZoneSimulation.DEVELOPMENT_INTERVAL_MINUTES);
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
        grid.put(new Point(5, 0), structureColors.INDUSTRIAL_BUSINESS);
        grid.put(new Point(6, 0), structureColors.INDUSTRIAL_BUSINESS);
        grid.put(new Point(7, 0), structureColors.INDUSTRIAL_BUSINESS);
        grid.put(new Point(8, 0), structureColors.INDUSTRIAL_BUSINESS);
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

        assertEquals(150, new ZoneSimulation().calculateDailyIncome(grid));
    }

    @Test
    public void residentialUpgradesUnlockWithServicesUtilitiesAndAvailableJobs() {
        Map<Point, structureColors> grid = new HashMap<>();
        Point home = new Point(0, 0);
        grid.put(home, structureColors.LOW_RESIDENTIAL_HOME);
        ZoneSimulation simulation = new ZoneSimulation();

        assertEquals(structureColors.MEDIUM_RESIDENTIAL_HOME,
                simulation.getResidentialUpgradeTarget(structureColors.HOUSE));
        assertEquals(structureColors.MEDIUM_RESIDENTIAL_HOME,
                simulation.getResidentialUpgradeTarget(structureColors.LOW_RESIDENTIAL_HOME));
        assertEquals(structureColors.HIGH_RESIDENTIAL_HOME,
                simulation.getResidentialUpgradeTarget(structureColors.TOWNHOUSE));
        assertNull(simulation.getResidentialUpgradeTarget(structureColors.APARTMENT));
        assertEquals(75, simulation.getResidentialUpgradeCost(
                structureColors.LOW_RESIDENTIAL_HOME, Biome.PLAINS));
        assertEquals(300, simulation.getResidentialUpgradeCost(
                structureColors.MEDIUM_RESIDENTIAL_HOME, Biome.FOREST));
        assertFalse(simulation.meetsResidentialUpgradeRequirements(grid, home));

        grid.put(new Point(-1, 0), structureColors.POWERPLANT);
        grid.put(new Point(-1, 1), structureColors.WATERTOWER);
        grid.put(new Point(0, 1), structureColors.POPOSTATION);
        grid.put(new Point(1, 0), structureColors.HOSPITAL);
        grid.put(new Point(0, -1), structureColors.FIRESTATION);
        grid.put(new Point(3, 0), structureColors.INDUSTRIAL_BUSINESS);
        grid.put(new Point(4, 0), structureColors.INDUSTRIAL_BUSINESS);

        assertEquals(0, simulation.calculateProjectedUnemploymentAfterUpgrade(grid, home));
        assertTrue(simulation.meetsResidentialUpgradeRequirements(grid, home));

        grid.put(home, structureColors.MEDIUM_RESIDENTIAL_HOME);
        assertEquals(10, simulation.calculateProjectedUnemploymentAfterUpgrade(grid, home));
        assertTrue(simulation.meetsResidentialUpgradeRequirements(grid, home));

        grid.remove(new Point(4, 0));
        assertEquals(20, simulation.calculateProjectedUnemploymentAfterUpgrade(grid, home));
        assertFalse(simulation.meetsResidentialUpgradeRequirements(grid, home));
    }

    @Test
    public void higherDensityHomesEarnMoreDailyIncome() {
        assertEquals(15, structureColors.LOW_RESIDENTIAL_HOME.getDailyIncome());
        assertEquals(35, structureColors.MEDIUM_RESIDENTIAL_HOME.getDailyIncome());
        assertEquals(60, structureColors.HIGH_RESIDENTIAL_HOME.getDailyIncome());
    }

    @Test
    public void utilitiesAndServicesPayUpkeepBasedOnProductiveBuildingsServed() {
        Map<Point, structureColors> grid = new HashMap<>();
        Point powerPlant = new Point(0, 0);
        Point waterTower = new Point(0, 1);
        Point school = new Point(2, 0);
        Point unservedHome = new Point(30, 0);
        grid.put(powerPlant, structureColors.POWERPLANT);
        grid.put(waterTower, structureColors.WATERTOWER);
        grid.put(new Point(1, 0), structureColors.LOW_RESIDENTIAL_HOME);
        grid.put(school, structureColors.SCHOOL);
        grid.put(new Point(3, 0), structureColors.INDUSTRIAL_BUSINESS);
        grid.put(unservedHome, structureColors.LOW_RESIDENTIAL_HOME);
        ZoneSimulation simulation = new ZoneSimulation();

        assertEquals(9, simulation.calculateDailyUpkeepAt(grid, powerPlant));
        assertEquals(8, simulation.calculateDailyUpkeepAt(grid, waterTower));
        assertEquals(6, simulation.calculateDailyUpkeepAt(grid, school));
        assertEquals(0, simulation.calculateDailyUpkeepAt(grid, unservedHome));
        assertEquals(23, simulation.calculateDailyUpkeep(grid));
    }

    @Test
    public void nearbySchoolBonusOffsetsSchoolUpkeep() {
        Map<Point, structureColors> grid = new HashMap<>();
        grid.put(new Point(0, 0), structureColors.POWERPLANT);
        grid.put(new Point(0, 1), structureColors.WATERTOWER);
        grid.put(new Point(1, 1), structureColors.SCHOOL);
        grid.put(new Point(2, 0), structureColors.LOW_RESIDENTIAL_HOME);

        ZoneSimulation simulation = new ZoneSimulation();
        assertEquals(20, simulation.calculateDailyUpkeep(grid));
        assertEquals(0, simulation.calculateDailyNetIncome(grid));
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
        grid.put(new Point(4, 0), structureColors.COMMERCIAL_BUSINESS);
        grid.put(new Point(5, 0), structureColors.INDUSTRIAL_ZONE);

        ZoneSimulation simulation = new ZoneSimulation();
        assertEquals(50, simulation.calculatePopulation(grid));
        assertEquals(20, simulation.calculateAvailableJobs(grid));
        assertEquals(30, simulation.calculateUnemployment(grid));
    }

    @Test
    public void residentialGrowthWaitsForJobsWhenUnemploymentWouldExceedTen() {
        Map<Point, structureColors> grid = new HashMap<>();
        Map<Point, Long> startMinutes = new HashMap<>();
        Point lowResidentialZone = new Point(1, 0);
        Point commercialZone = new Point(2, 0);
        grid.put(new Point(-1, 0), structureColors.POWERPLANT);
        grid.put(new Point(-1, 1), structureColors.WATERTOWER);
        grid.put(new Point(0, 0), structureColors.MEDIUM_RESIDENTIAL_HOME);
        grid.put(new Point(1, 1), structureColors.ROAD);
        grid.put(new Point(2, 1), structureColors.ROAD);
        grid.put(lowResidentialZone, structureColors.LOW_RESIDENTIAL_ZONE);
        grid.put(commercialZone, structureColors.COMMERCIAL_ZONE);
        startMinutes.put(lowResidentialZone, 0L);
        startMinutes.put(commercialZone, 0L);
        ZoneSimulation simulation = new ZoneSimulation();
        long elapsedGameMinutes = ZoneSimulation.DEVELOPMENT_INTERVAL_MINUTES;

        assertEquals(15, simulation.calculateUnemployment(grid));
        assertEquals(1, simulation.developMatureZones(
                grid, startMinutes, elapsedGameMinutes));
        assertEquals(structureColors.LOW_RESIDENTIAL_ZONE, grid.get(lowResidentialZone));
        assertEquals(structureColors.COMMERCIAL_BUSINESS, grid.get(commercialZone));
        assertEquals(5, simulation.calculateUnemployment(grid));

        assertEquals(1, simulation.developMatureZones(
                grid, startMinutes, elapsedGameMinutes));
        assertEquals(structureColors.LOW_RESIDENTIAL_HOME, grid.get(lowResidentialZone));
        assertEquals(10, simulation.calculateUnemployment(grid));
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
        grid.put(new Point(5, 0), structureColors.INDUSTRIAL_BUSINESS);
        grid.put(new Point(6, 0), structureColors.INDUSTRIAL_BUSINESS);
        grid.put(highDensityZone, structureColors.HIGH_RESIDENTIAL_ZONE);
        startMinutes.put(highDensityZone, 0L);
        ZoneSimulation simulation = new ZoneSimulation();

        assertEquals(0, simulation.calculateSafetyScore(grid, highDensityZone));
        assertEquals(0, simulation.developMatureZones(grid, startMinutes,
                ZoneSimulation.DEVELOPMENT_INTERVAL_MINUTES));

        grid.put(new Point(2, 2), structureColors.POPOSTATION);
        assertEquals(85, simulation.calculateSafetyScore(grid, highDensityZone));
        assertEquals(1, simulation.developMatureZones(grid, startMinutes,
                ZoneSimulation.DEVELOPMENT_INTERVAL_MINUTES));
        assertEquals(structureColors.HIGH_RESIDENTIAL_HOME, grid.get(highDensityZone));
    }

    @Test
    public void policeCoverageHasExpandedRadiusAndGentlerFalloff() {
        Map<Point, structureColors> grid = new HashMap<>();
        Point station = new Point(0, 0);
        grid.put(station, structureColors.POPOSTATION);
        grid.put(new Point(0, 1), structureColors.POWERPLANT);
        grid.put(new Point(1, 1), structureColors.WATERTOWER);
        ZoneSimulation simulation = new ZoneSimulation();

        assertEquals(10, ZoneSimulation.POLICE_STATION_RANGE);
        assertEquals(100, simulation.calculateSafetyScore(grid, station));
        assertEquals(70, simulation.calculateSafetyScore(grid, new Point(0, 4)));
        assertEquals(40, simulation.calculateSafetyScore(grid, new Point(8, 0)));
        assertEquals(25, simulation.calculateSafetyScore(grid, new Point(10, 0)));
        assertEquals(0, simulation.calculateSafetyScore(grid, new Point(11, 0)));
        assertEquals(0, simulation.calculateSafetyScore(grid, new Point(8, 8)));
    }

    @Test
    public void healthFireAndParkCoverageUseExpandedRadiusAndGentlerFalloff() {
        Map<Point, structureColors> grid = new HashMap<>();
        grid.put(new Point(-1, 0), structureColors.POWERPLANT);
        grid.put(new Point(-1, 1), structureColors.WATERTOWER);
        grid.put(new Point(0, 0), structureColors.HOSPITAL);
        grid.put(new Point(1, 0), structureColors.FIRESTATION);
        grid.put(new Point(2, 0), structureColors.PARK);
        ZoneSimulation simulation = new ZoneSimulation();

        assertEquals(10, ZoneSimulation.COMMUNITY_SERVICE_RANGE);
        assertEquals(25, simulation.calculateHealthScore(grid, new Point(10, 0)));
        assertEquals(25, simulation.calculateFireSafetyScore(grid, new Point(11, 0)));
        assertEquals(25, simulation.calculateHappinessScore(grid, new Point(12, 0)));
        assertEquals(0, simulation.calculateHealthScore(grid, new Point(11, 0)));
    }

    @Test
    public void stadiumsGreatlyIncreaseHappinessAcrossAWideRadiusWhenActive() {
        Map<Point, structureColors> grid = new HashMap<>();
        grid.put(new Point(0, 0), structureColors.STADIUM);
        grid.put(new Point(0, 1), structureColors.POWERPLANT);
        grid.put(new Point(1, 1), structureColors.WATERTOWER);
        ZoneSimulation simulation = new ZoneSimulation();

        assertEquals(20, ZoneSimulation.STADIUM_RANGE);
        assertEquals(100, simulation.calculateHappinessScore(grid, new Point(0, 0)));
        assertEquals(63, simulation.calculateHappinessScore(grid, new Point(10, 0)));
        assertEquals(25, simulation.calculateHappinessScore(grid, new Point(20, 0)));
        assertEquals(0, simulation.calculateHappinessScore(grid, new Point(21, 0)));

        Map<Point, structureColors> inactiveStadium = new HashMap<>();
        inactiveStadium.put(new Point(0, 0), structureColors.STADIUM);
        assertEquals(0, simulation.calculateHappinessScore(inactiveStadium, new Point(0, 0)));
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
        assertEquals(35, simulation.calculateDailyIncome(grid));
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
        grid.put(new Point(1, 3), structureColors.INDUSTRIAL_BUSINESS);
        grid.put(new Point(2, 3), structureColors.INDUSTRIAL_BUSINESS);
        grid.put(new Point(16, 3), structureColors.INDUSTRIAL_BUSINESS);
        grid.put(new Point(17, 3), structureColors.INDUSTRIAL_BUSINESS);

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
        long growthInterval = simulation.getDevelopmentIntervalMinutes(grid, home);
        assertEquals(0, simulation.developMatureZones(grid, startMinutes, growthInterval - 1));
        assertEquals(1, simulation.developMatureZones(grid, startMinutes, growthInterval));
    }

    @Test
    public void schoolsAddFlatIncomeToNearbyMoneyMakingBuildings() {
        Map<Point, structureColors> grid = new HashMap<>();
        grid.put(new Point(0, 0), structureColors.POWERPLANT);
        grid.put(new Point(0, 1), structureColors.WATERTOWER);
        grid.put(new Point(1, 1), structureColors.SCHOOL);
        grid.put(new Point(8, 0), structureColors.WATERTOWER);
        grid.put(new Point(2, 0), structureColors.LOW_RESIDENTIAL_HOME);
        grid.put(new Point(3, 0), structureColors.MEDIUM_RESIDENTIAL_HOME);
        grid.put(new Point(4, 0), structureColors.HIGH_RESIDENTIAL_HOME);
        grid.put(new Point(2, 1), structureColors.INDUSTRIAL);
        grid.put(new Point(3, 1), structureColors.COMMERCIAL);
        grid.put(new Point(4, 1), structureColors.INDUSTRIAL_BUSINESS);
        grid.put(new Point(5, 1), structureColors.COMMERCIAL_BUSINESS);
        grid.put(new Point(22, 0), structureColors.LOW_RESIDENTIAL_HOME);

        ZoneSimulation simulation = new ZoneSimulation();
        assertEquals(20, simulation.calculateDailyIncomeAt(grid, new Point(2, 0)), 0.001);
        assertEquals(40, simulation.calculateDailyIncomeAt(grid, new Point(3, 0)), 0.001);
        assertEquals(65, simulation.calculateDailyIncomeAt(grid, new Point(4, 0)), 0.001);
        assertEquals(25, simulation.calculateDailyIncomeAt(grid, new Point(2, 1)), 0.001);
        assertEquals(25, simulation.calculateDailyIncomeAt(grid, new Point(3, 1)), 0.001);
        assertEquals(25, simulation.calculateDailyIncomeAt(grid, new Point(4, 1)), 0.001);
        assertEquals(25, simulation.calculateDailyIncomeAt(grid, new Point(5, 1)), 0.001);
        assertEquals(15, simulation.calculateDailyIncomeAt(grid, new Point(22, 0)), 0.001);
        assertEquals(240, simulation.calculateDailyIncome(grid));
    }
}