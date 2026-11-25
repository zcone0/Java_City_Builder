package domainpackage.model.structure;


/**
 * Abstract class for structures
 */
public abstract class Structure
{
    // instance variables
    private final int BUILDING_NUMBER;
    private int coverageRange;
    // maybe add a structure enum for many variables

    /**
     * Strucutre Constructor 
     */
    public Structure(int buildingNumber, int coverageRange)
    {
        // initialise instance variables
        this.BUILDING_NUMBER = buildingNumber; // useless number maybe
        this.coverageRange = coverageRange;
    }
    
    public int getBuildingNumber(){return this.BUILDING_NUMBER;}
    public int getCoverageRange(){return this.coverageRange;}

    public abstract void doSomething();
}