package domainpackage.model.structure;


/**
 * Enumeration class structureColors 
 * change name later
 * add different structures aswell
 */
public enum structureColors
{
    HOUSE(0xF41717, 1), // Red
    TOWNHOUSE(0xF49C11, 1), // Orange
    APARTMENT(0xFCFF28, 1), // Yellow
    PARK(0x2A6900, 70000), // Dark Green
    STORE(0x690056, 120000), // Purple
    ROAD(0x8A8A8A, 30000), // Grey
    POWERPLANT(0x16FF00, 1000000), // Bright green
    WATERTOWER(0x00F7EE, 1), // CYAN
    SCHOOL(0xBF006B, 1), // Pink ish
    HOSPITAL(0xFFFFFF, 1), // White
    POPOSTATION(0x2800AA, 1), // Blue
    FIRESTATION(0xFF0000, 1), // Red
    BUSSTOP(0xA04600, 1), // Brown
    LIBRARY(0xC08E00, 1), // MUSTARD!
    STADIUM(0x0B5351, 1), // 
    BLACK(0x000000, 0); // Black  if null
    
    
    private int hexColor;
    private int defaultCost;
    structureColors(int hexColor, int defaultCost){
        this.hexColor = hexColor;
        this.defaultCost = defaultCost;
    }
    
    public int getHexColor() {
        return this.hexColor;
    }
    public int getDefaultCost() {
        return this.defaultCost;
    }
}