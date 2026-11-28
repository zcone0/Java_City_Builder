package domainpackage.model.structure;


/**
 * Interface for better abstraction 
 */
public interface StructureInterface  
{
    int getXPosition();

    int getYPosition();
    
    String getStructureName();
    
    int getCoverageRange();


    double getDailyIncome();

    int getNumResidents();

    double getCostToBuild();
    
    int getNumEmployeePositions();
    
    // ObjectType getStructureImage(); // if we need this

    void updateCost();
}