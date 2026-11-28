package domainpackage.model.structure;



/**
 * Abstract class for structures
 * implements the structure interface
 */
public abstract class Structure implements StructureInterface
{
    // instance variables
    private int xPos;
    private int yPos;
    private String structureName;

    private int coverageRange;

    /**
     * Strucutre Constructor 
     */
    public Structure(int xPos, int yPos,  String structureName, int coverageRange)
    {
        // initialise instance variables
        this.xPos = xPos; // tile xy
        this.yPos = yPos;
        this.structureName = structureName; // structure type (house, store, factory, etc)
        
        this.coverageRange = coverageRange;
    }
    
    @Override
    public int getXPosition() {return this.xPos;}

    @Override
    public int getYPosition() {return this.yPos;}

    @Override
    public String getStructureName() {return this.structureName;}
    
    @Override
    public int getCoverageRange(){return this.coverageRange;}

    
    // Abstract methods
    public abstract double getDailyIncome(); // like if they are a store

    public abstract int getNumResidents(); // for residential 

    public abstract double getCostToBuild(); // gotta cost something

    public abstract int getNumEmployeePositions(); // for estimating scores, like 'happieness'
    
    // public abstract ObjectType getStructureImage(); // if we need this
    
    
    public abstract void updateCost();
}