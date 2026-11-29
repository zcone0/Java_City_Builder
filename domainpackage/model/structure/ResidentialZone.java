package domainpackage.model.structure;


/**
 * For all your housing needs
 */
public class ResidentialZone extends Structure
{
    // instance variables
    private final int MAX_NUM_OF_FAMILIES;

    /**
     * Constructor for objects of class ResidentialZone
     */
    public ResidentialZone(int xPos, int yPos,  String structureName, int coverageRange, int maxNumOfFamilies)
    {
        // initialise instance variables
        super(xPos, yPos, structureName, coverageRange);
        this.MAX_NUM_OF_FAMILIES = (maxNumOfFamilies <= 0) ? 1 : maxNumOfFamilies; // could be covered in an ENUM 
    }

    @Override
    public double getDailyIncome(){
        return 0.0; // Household income
        // Philip - I'd likely factor in the income of industrial and commerical zones around and average
    }

    @Override
    public int getNumResidents(){
        return -1; // fill house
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