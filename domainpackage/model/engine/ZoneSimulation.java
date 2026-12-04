package domainpackage.model.engine;

import domainpackage.controller.Point;
import domainpackage.model.structure.structureColors;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ZoneSimulation {
    public static final long DEVELOPMENT_INTERVAL_MINUTES = 2L * 24 * 60;
    public static final int POLICE_STATION_RANGE = 8;
    public static final int COMMUNITY_SERVICE_RANGE = 8;
    public static final int POWER_PLANT_RANGE = 25;
    public static final int WATER_TOWER_RANGE = 16;
    public static final int SCHOOL_RANGE = 20;
    public static final int JOBS_PER_INDUSTRIAL_BUSINESS = 10;
    private static final double PARK_GROWTH_BONUS = 0.10;
    private static final double SCHOOL_PRODUCTION_BONUS = 0.10;

    public int developMatureZones(Map<Point, structureColors> grid,
                                  Map<Point, Long> zoneStartMinutes,
                                  long elapsedGameMinutes) {
        List<Map.Entry<Point, structureColors>> tiles = new ArrayList<>(grid.entrySet());
        int developedCount = 0;

        for (Map.Entry<Point, structureColors> tile : tiles) {
            Point location = tile.getKey();
            structureColors zone = tile.getValue();
            if (!zone.isZone() || zone.isDevelopedZone()) {
                continue;
            }

            Long startMinute = zoneStartMinutes.get(location);
            if (startMinute == null) {
                zoneStartMinutes.put(location, elapsedGameMinutes);
                continue;
            }
            if (elapsedGameMinutes - startMinute
                    < getDevelopmentIntervalMinutes(grid, location)) {
                continue;
            }

            if (hasAdjacentRoad(grid, location)
                    && meetsSafetyRequirement(grid, location, zone)
                    && meetsHealthAndFireRequirements(grid, location, zone)) {
                grid.put(location, zone.getDevelopedType());
                zoneStartMinutes.remove(location);
                developedCount++;
            }
        }
        return developedCount;
    }

    public int calculateDailyIncome(Map<Point, structureColors> grid) {
        double dailyIncome = 0;
        for (Point location : grid.keySet()) {
            dailyIncome += calculateDailyIncomeAt(grid, location);
        }
        return (int) Math.round(dailyIncome);
    }

    public double calculateDailyIncomeAt(Map<Point, structureColors> grid, Point location) {
        structureColors structure = grid.get(location);
        if (structure == null || structure.getDailyIncome() == 0
                || !isProductive(grid, location)) {
            return 0;
        }
        int nearbySchools = isIndustrialOrCommercial(structure)
                ? countProductiveSchools(grid, location) : 0;
        return structure.getDailyIncome()
                * (1.0 + SCHOOL_PRODUCTION_BONUS * nearbySchools);
    }

    public int calculatePopulation(Map<Point, structureColors> grid) {
        int population = 0;
        for (structureColors structure : grid.values()) {
            population += structure.getPopulation();
        }
        return population;
    }

    public int calculateAvailableJobs(Map<Point, structureColors> grid) {
        int availableJobs = 0;
        for (Map.Entry<Point, structureColors> tile : grid.entrySet()) {
            structureColors structure = tile.getValue();
            if (structure == structureColors.INDUSTRIAL
                    || structure == structureColors.INDUSTRIAL_BUSINESS) {
                if (!isProductive(grid, tile.getKey())) {
                    continue;
                }
                availableJobs += JOBS_PER_INDUSTRIAL_BUSINESS;
            }
        }
        return availableJobs;
    }

    public boolean isProductive(Map<Point, structureColors> grid, Point location) {
        structureColors structure = grid.get(location);
        if (structure == null || structure == structureColors.BLACK
                || structure == structureColors.ROAD
                || (structure.isZone() && !structure.isDevelopedZone())) {
            return false;
        }
        if (structure == structureColors.POWERPLANT
                || structure == structureColors.WATERTOWER) {
            return true;
        }
        return hasPowerCoverage(grid, location) && hasWaterCoverage(grid, location);
    }

    public boolean hasPowerCoverage(Map<Point, structureColors> grid, Point location) {
        return hasProviderInRange(grid, location, structureColors.POWERPLANT, POWER_PLANT_RANGE);
    }

    public boolean hasWaterCoverage(Map<Point, structureColors> grid, Point location) {
        return hasProviderInRange(grid, location, structureColors.WATERTOWER, WATER_TOWER_RANGE);
    }

    public int calculateSafetyScore(Map<Point, structureColors> grid, Point location) {
        return calculateServiceScore(grid, location, structureColors.POPOSTATION,
                POLICE_STATION_RANGE);
    }

    public int calculateHappinessScore(Map<Point, structureColors> grid, Point location) {
        int happiness = 0;
        for (int x = location.getX() - COMMUNITY_SERVICE_RANGE;
             x <= location.getX() + COMMUNITY_SERVICE_RANGE; x++) {
            for (int y = location.getY() - COMMUNITY_SERVICE_RANGE;
                 y <= location.getY() + COMMUNITY_SERVICE_RANGE; y++) {
                Point parkLocation = new Point(x, y);
                if (grid.get(parkLocation) == structureColors.PARK
                        && isProductive(grid, parkLocation)) {
                    happiness += getCoverageScore(parkLocation, location,
                            COMMUNITY_SERVICE_RANGE);
                }
            }
        }
        return Math.min(100, happiness);
    }

    public int calculateHealthScore(Map<Point, structureColors> grid, Point location) {
        return calculateServiceScore(grid, location, structureColors.HOSPITAL,
                COMMUNITY_SERVICE_RANGE);
    }

    public int calculateFireSafetyScore(Map<Point, structureColors> grid, Point location) {
        return calculateServiceScore(grid, location, structureColors.FIRESTATION,
                COMMUNITY_SERVICE_RANGE);
    }

    public long getDevelopmentIntervalMinutes(Map<Point, structureColors> grid,
                                              Point location) {
        int nearbyParks = countProductiveParks(grid, location);
        double growthMultiplier = 1.0 + PARK_GROWTH_BONUS * nearbyParks;
        return (long) Math.ceil(DEVELOPMENT_INTERVAL_MINUTES / growthMultiplier);
    }

    public int getGrowthSpeedBonusPercent(Map<Point, structureColors> grid, Point location) {
        return (int) Math.round(PARK_GROWTH_BONUS * 100
                * countProductiveParks(grid, location));
    }

    public int getMinimumSafety(structureColors zone) {
        return switch (zone) {
            case MEDIUM_RESIDENTIAL_ZONE -> 40;
            case HIGH_RESIDENTIAL_ZONE -> 70;
            default -> 0;
        };
    }

    public boolean meetsSafetyRequirement(Map<Point, structureColors> grid, Point location,
                                          structureColors zone) {
        return calculateSafetyScore(grid, location) >= getMinimumSafety(zone);
    }

    public int getMinimumHealth(structureColors zone) {
        return switch (zone) {
            case MEDIUM_RESIDENTIAL_ZONE -> 20;
            case HIGH_RESIDENTIAL_ZONE -> 35;
            default -> 0;
        };
    }

    public int getMinimumFireSafety(structureColors zone) {
        return switch (zone) {
            case MEDIUM_RESIDENTIAL_ZONE -> 35;
            case HIGH_RESIDENTIAL_ZONE -> 40;
            default -> 0;
        };
    }

    public boolean meetsHealthAndFireRequirements(Map<Point, structureColors> grid,
                                                  Point location,
                                                  structureColors zone) {
        return calculateHealthScore(grid, location) >= getMinimumHealth(zone)
                && calculateFireSafetyScore(grid, location) >= getMinimumFireSafety(zone);
    }

    private int calculateServiceScore(Map<Point, structureColors> grid, Point location,
                                      structureColors provider, int range) {
        int score = 0;
        for (int x = location.getX() - range; x <= location.getX() + range; x++) {
            for (int y = location.getY() - range; y <= location.getY() + range; y++) {
                Point providerLocation = new Point(x, y);
                if (grid.get(providerLocation) == provider
                        && isProductive(grid, providerLocation)) {
                    score = Math.max(score,
                            getCoverageScore(providerLocation, location, range));
                }
            }
        }
        return score;
    }

    private int getCoverageScore(Point provider, Point location, int range) {
        double deltaX = provider.getX() - location.getX();
        double deltaY = provider.getY() - location.getY();
        double distance = Math.sqrt(deltaX * deltaX + deltaY * deltaY);
        if (distance > range) {
            return 0;
        }
        return (int) Math.round(100.0 * (1.0 - distance / range));
    }

    private boolean hasProviderInRange(Map<Point, structureColors> grid, Point location,
                                       structureColors provider, int range) {
        for (int x = location.getX() - range; x <= location.getX() + range; x++) {
            for (int y = location.getY() - range; y <= location.getY() + range; y++) {
                int deltaX = x - location.getX();
                int deltaY = y - location.getY();
                if (deltaX * deltaX + deltaY * deltaY <= range * range
                        && grid.get(new Point(x, y)) == provider) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean isWithinRange(Point first, Point second, int range) {
        int deltaX = first.getX() - second.getX();
        int deltaY = first.getY() - second.getY();
        return deltaX * deltaX + deltaY * deltaY <= range * range;
    }

    private int countProductiveParks(Map<Point, structureColors> grid, Point location) {
        int parks = 0;
        for (int x = location.getX() - COMMUNITY_SERVICE_RANGE;
             x <= location.getX() + COMMUNITY_SERVICE_RANGE; x++) {
            for (int y = location.getY() - COMMUNITY_SERVICE_RANGE;
                 y <= location.getY() + COMMUNITY_SERVICE_RANGE; y++) {
                Point parkLocation = new Point(x, y);
                if (grid.get(parkLocation) == structureColors.PARK
                        && isProductive(grid, parkLocation)
                        && isWithinRange(parkLocation, location, COMMUNITY_SERVICE_RANGE)) {
                    parks++;
                }
            }
        }
        return parks;
    }

    private int countProductiveSchools(Map<Point, structureColors> grid, Point location) {
        int schools = 0;
        for (int x = location.getX() - SCHOOL_RANGE; x <= location.getX() + SCHOOL_RANGE; x++) {
            for (int y = location.getY() - SCHOOL_RANGE; y <= location.getY() + SCHOOL_RANGE; y++) {
                Point schoolLocation = new Point(x, y);
                if (grid.get(schoolLocation) == structureColors.SCHOOL
                        && isProductive(grid, schoolLocation)
                        && isWithinRange(schoolLocation, location, SCHOOL_RANGE)) {
                    schools++;
                }
            }
        }
        return schools;
    }

    private boolean isIndustrialOrCommercial(structureColors structure) {
        return switch (structure) {
            case INDUSTRIAL, INDUSTRIAL_BUSINESS, COMMERCIAL, COMMERCIAL_BUSINESS -> true;
            default -> false;
        };
    }

    private boolean hasAdjacentRoad(Map<Point, structureColors> grid, Point location) {
        return grid.get(new Point(location.getX() + 1, location.getY())) == structureColors.ROAD
                || grid.get(new Point(location.getX() - 1, location.getY())) == structureColors.ROAD
                || grid.get(new Point(location.getX(), location.getY() + 1)) == structureColors.ROAD
                || grid.get(new Point(location.getX(), location.getY() - 1)) == structureColors.ROAD;
    }
}