package domainpackage.model.structure;


/**
 * Industrial information and impact
 */
public class IndustrialZone extends Structure
{
    // instance variables
    private final int JOB_COUNT;
    private final double NOISE_POLLUTION;
    private final double AIR_POLLUTION;


    /**
     * Constructor for objects of class ResidentialZone
     */
    public IndustrialZone(int xPos, int yPos,  String structureName, int coverageRange, int jobCount, double noisePollution, double airPollution)
    {
        // initialise instance variables
        super(xPos, yPos, structureName, coverageRange);
        this.JOB_COUNT = (jobCount <= 0) ? 1 : jobCount; // could be covered in an ENUM 
        this.NOISE_POLLUTION = (noisePollution <= 0) ? 1 : noisePollution; // could be covered in an ENUM
        this.AIR_POLLUTION = (airPollution <= 0) ? 1 : airPollution; // could be covered in an ENUM
    }

    @Override
    public double getDailyIncome(){
        return 0.0; // Average income of workers there
    }

    @Override
    public int getNumResidents(){
        return -1; // idk maybe number of residents that work there
    }

    @Override
    public double getCostToBuild(){
        return 100.0; // some arbitrary price 
    }

    @Override
    public int getNumEmployeePositions(){
        return 0;
    }
    
    // public abstract ImageType getStructureImage(); // if we need this
    
    @Override
    public void updateCost(){
        // gotta figure out what to do with this.
    }
}