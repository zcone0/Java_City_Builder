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
    public ResidentialZone(int buildingNumber, int coverageRange, int maxNumOfFamilies)
    {
        // initialise instance variables
        super(buildingNumber, coverageRange);
        this.MAX_NUM_OF_FAMILIES = (maxNumOfFamilies <= 0) ? 1 : maxNumOfFamilies; // could be covered in an ENUM 
    }

    @Override
    public void doSomething(){
        System.out.println("Useless function");
    }
}