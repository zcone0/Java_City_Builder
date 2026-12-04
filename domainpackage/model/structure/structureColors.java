package domainpackage.model.structure;

import domainpackage.model.engine.Biome;

/**
 * Enumeration class structureColors 
 * change name later
 * add different structures aswell
 */
public enum structureColors
{
    HOUSE(0xF41717, 100, "Low-density housing for a small number of residents."),
    TOWNHOUSE(0xF49C11, 150, "Townhomes that add residents while using limited land."),
    APARTMENT(0xFCFF28, 250, "Apartments that accommodate many residents."),
    PARK(0x2A6900, 100, "A green public space that improves neighborhood quality."),
    STORE(0x690056, 300, "A local shop that provides goods and commercial activity."),
    ROAD(0x8A8A8A, 10, "Connects tiles and provides access for nearby buildings."),
    POWERPLANT(0x16FF00, 1000, "Generates electricity to support the city's development."),
    WATERTOWER(0x00F7EE, 500, "Supplies water to homes and city services."),
    SCHOOL(0xBF006B, 500, "Educates residents and supports a growing community."),
    HOSPITAL(0xFFFFFF, 750, "Provides healthcare and emergency treatment."),
    POPOSTATION(0x2800AA, 400, "Provides policing and helps protect the city."),
    FIRESTATION(0xFF0000, 400, "Responds to fires and other local emergencies."),
    BUSSTOP(0xA04600, 150, "Gives residents a place to board public transit."),
    LIBRARY(0xC08E00, 350, "Offers residents access to books and learning."),
    STADIUM(0x0B5351, 1000, "A large venue for sports and community events."),
    INDUSTRIAL(0x76543A, 400, "An industrial zone for manufacturing and jobs."),
    COMMERCIAL(0xD17A22, 300, "A commercial zone for shops and businesses."),
    LOW_RESIDENTIAL_ZONE(0xF41717, 100, "A low-density residential area that gradually develops homes."),
    LOW_RESIDENTIAL_HOME(0xF41717, 100, "A developed low-density home that earns $2 per in-game day."),
    MEDIUM_RESIDENTIAL_ZONE(0xF49C11, 150, "A medium-density area that gradually develops townhomes."),
    MEDIUM_RESIDENTIAL_HOME(0xF49C11, 150, "A townhome that houses 15 residents and earns $4 per in-game day."),
    HIGH_RESIDENTIAL_ZONE(0xFCFF28, 250, "A high-density area that gradually develops apartments."),
    HIGH_RESIDENTIAL_HOME(0xFCFF28, 250, "An apartment that houses 30 residents and earns $6 per in-game day."),
    INDUSTRIAL_ZONE(0x76543A, 400, "An industrial area that develops factories and jobs over time."),
    INDUSTRIAL_BUSINESS(0x76543A, 400, "An industrial factory that provides jobs and earns income when supplied."),
    COMMERCIAL_ZONE(0xD17A22, 300, "A commercial area that develops shops and businesses over time."),
    COMMERCIAL_BUSINESS(0xD17A22, 300, "A commercial business that earns income when supplied."),
    BLACK(0x000000, 0, "This structure type is unavailable.");
    
    private final int hexColor;
    private final int defaultCost;
    private final String description;

    structureColors(int hexColor, int defaultCost, String description){
        this.hexColor = hexColor;
        this.defaultCost = defaultCost;
        this.description = description;
    }
    
    public int getHexColor() {
        return this.hexColor;
    }
    public int getDefaultCost() {
        return this.defaultCost;
    }

    public String getDescription() {
        return description;
    }

    public String getServiceEffect() {
        return switch (this) {
            case POPOSTATION -> "Safety: up to 100% within an 8-tile radius, fading with distance. Requires power and water.";
            case INDUSTRIAL, INDUSTRIAL_BUSINESS -> "Industrial production: +10 jobs and $2 daily income per active business. "
                    + "Requires power and water; nearby schools increase income.";
            case INDUSTRIAL_ZONE -> "Develops into a factory with jobs and income. "
                    + "Requires road access, power, and water to produce.";
            case COMMERCIAL, COMMERCIAL_BUSINESS -> "Commercial production: $2 daily income per active business. "
                    + "Requires power and water; nearby schools increase income.";
            case COMMERCIAL_ZONE -> "Develops into shops and businesses. "
                    + "Requires road access, power, and water to earn income.";
            case LOW_RESIDENTIAL_HOME -> "Population: +5 residents. Income: $2 per in-game day when powered and watered.";
            case MEDIUM_RESIDENTIAL_HOME -> "Townhome: +15 residents. Income: $4 per day when powered and watered.";
            case HIGH_RESIDENTIAL_HOME -> "Apartment: +30 residents. Income: $6 per day when powered and watered.";
            case LOW_RESIDENTIAL_ZONE -> "Growth: no safety, health, or fire requirement; adds 5 residents when developed.";
            case MEDIUM_RESIDENTIAL_ZONE -> "Townhome growth needs 40% safety, 20% health, and 35% fire safety; adds 15 residents.";
            case HIGH_RESIDENTIAL_ZONE -> "Apartment growth needs 70% safety, 35% health, and 40% fire safety; adds 30 residents.";
            case PARK -> "Happiness: each active park within 8 tiles speeds residential growth by 10%. Requires power and water.";
            case POWERPLANT -> "Power: covers buildings within a 25-tile radius. Power plants operate without utility coverage.";
            case WATERTOWER -> "Water: covers buildings within a 16-tile radius. Water towers operate without utility coverage.";
            case SCHOOL -> "Production: each active school within 20 tiles adds 10% daily income to industrial and commercial buildings. Requires power and water.";
            case HOSPITAL -> "Health: up to 100% within an 8-tile radius, fading with distance. Requires power and water.";
            case FIRESTATION -> "Fire safety: up to 100% within an 8-tile radius, fading with distance. Requires power and water.";
            case BUSSTOP -> "Service: provides public transit access.";
            case LIBRARY -> "Service: provides learning and community resources.";
            case STADIUM -> "Service: provides sports and community events.";
            case ROAD -> "Connects nearby buildings to the road network; roads do not require utilities.";
            default -> "Service effect: connects nearby buildings to the road network.";
        };
    }

    public int getPopulation() {
        return switch (this) {
            case HOUSE, LOW_RESIDENTIAL_HOME -> 5;
            case TOWNHOUSE, MEDIUM_RESIDENTIAL_HOME -> 15;
            case APARTMENT, HIGH_RESIDENTIAL_HOME -> 30;
            default -> 0;
        };
    }

    public boolean isResidentialHome() {
        return switch (this) {
            case HOUSE, LOW_RESIDENTIAL_HOME,
                    TOWNHOUSE, MEDIUM_RESIDENTIAL_HOME,
                    APARTMENT, HIGH_RESIDENTIAL_HOME -> true;
            default -> false;
        };
    }

    public boolean isZone() {
        return switch (this) {
            case LOW_RESIDENTIAL_ZONE, LOW_RESIDENTIAL_HOME,
                    MEDIUM_RESIDENTIAL_ZONE, MEDIUM_RESIDENTIAL_HOME,
                    HIGH_RESIDENTIAL_ZONE, HIGH_RESIDENTIAL_HOME,
                    INDUSTRIAL_ZONE, INDUSTRIAL_BUSINESS,
                    COMMERCIAL_ZONE, COMMERCIAL_BUSINESS -> true;
            default -> false;
        };
    }

    public boolean isDevelopedZone() {
        return switch (this) {
            case LOW_RESIDENTIAL_HOME, MEDIUM_RESIDENTIAL_HOME, HIGH_RESIDENTIAL_HOME,
                    INDUSTRIAL_BUSINESS, COMMERCIAL_BUSINESS -> true;
            default -> false;
        };
    }

    public structureColors getDevelopedType() {
        return switch (this) {
            case LOW_RESIDENTIAL_ZONE -> LOW_RESIDENTIAL_HOME;
            case MEDIUM_RESIDENTIAL_ZONE -> MEDIUM_RESIDENTIAL_HOME;
            case HIGH_RESIDENTIAL_ZONE -> HIGH_RESIDENTIAL_HOME;
            case INDUSTRIAL_ZONE -> INDUSTRIAL_BUSINESS;
            case COMMERCIAL_ZONE -> COMMERCIAL_BUSINESS;
            default -> this;
        };
    }

    public int getDailyIncome() {
        return switch (this) {
            case HOUSE, LOW_RESIDENTIAL_HOME, INDUSTRIAL, INDUSTRIAL_BUSINESS,
                    COMMERCIAL, COMMERCIAL_BUSINESS -> 2;
            case TOWNHOUSE, MEDIUM_RESIDENTIAL_HOME -> 4;
            case APARTMENT, HIGH_RESIDENTIAL_HOME -> 6;
            default -> 0;
        };
    }

    public int getBuildCost(Biome biome) {
        return Math.round(defaultCost * biome.getBuildCostMultiplier());
    }

    public int getDemolitionRefund(Biome biome) {
        return Math.round(getBuildCost(biome) * 0.8f);
    }
}