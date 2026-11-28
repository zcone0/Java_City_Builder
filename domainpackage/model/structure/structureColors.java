package domainpackage.model.structure;


/**
 * Enumeration class structureColors 
 * change name later
 * add different structures aswell
 */
public enum structureColors
{
    HOUSE(0xF41717), // Red
    TOWNHOUSE(0xF49C11), // Orange
    APARTMENT(0xFCFF28), // Yellow
    PARK(0x2A6900), // Dark Green
    STORE(0x690056), // Purple
    ROAD(0x8A8A8A), // Grey
    POWERPLANT(0x16FF00), // Bright green
    WATERTOWER(0x00F7EE), // CYAN
    SCHOOL(0xBF006B), // Pink ish
    HOSPITAL(0xFFFFFF), // White
    POPOSTATION(0x2800AA), // Blue
    FIRESTATION(0xFF0000), // Red
    BUSSTOP(0xA04600), // Brown
    LIBRARY(0xC08E00), // MUSTARD!
    STADIUM(0x0B5351), // 
    BLACK(0x000000); // Black  if null
    
    
    private int hexColor;
    structureColors(int hexColor){
        this.hexColor = hexColor;
    }
    
    public int getHexColor() {
        return this.hexColor;
    }
}