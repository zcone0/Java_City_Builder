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
    BLACK(0x000000); // Black  if null
    
    private int hexColor;
    structureColors(int hexColor){
        this.hexColor = hexColor;
    }
    
    public int getHexColor() {
        return this.hexColor;
    }
}