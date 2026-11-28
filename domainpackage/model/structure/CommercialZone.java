package domainpackage.model.structure;


/**
 * Shopping stuff; likely has jobs, less than industrial
 * Would increase happiness value
 */
public class CommercialZone extends Structure
{
    // instance variables
    private final int JOB_COUNT;

    /**
     * Constructor for objects of class ResidentialZone
     */
    public CommercialZone(int xPos, int yPos,  String structureName, int coverageRange, int jobCount)
    {
        // initialise instance variables
        super(xPos, yPos, structureName, coverageRange);
        this.JOB_COUNT = (jobCount <= 0) ? 1 : jobCount; // could be covered in an ENUM 
    }

    @Override
    public double getDailyIncome(){
        return 0.0; // Average income of the commercialZone
    }

    @Override
    public int getNumResidents(){
        return -1; // number of people who work there
    }

    @Override
    public double getCostToBuild(){
        return 100.0; // some arbitrary price 
    }

    @Override
    public int getNumEmployeePositions(){
        return 0; //number of people who can work there
    }
    
    // public abstract ImageType getStructureImage(); // if we need this
    
    @Override
    public void updateCost(){
        // gotta figure out what to do with this.
    }
}