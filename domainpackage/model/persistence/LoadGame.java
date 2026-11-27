package domainpackage.model.persistence;


/**
 * Loading the game!
 */
public class LoadGame
{
    // instance variables 
    private final String FILENAME;

    /**
     * Constructor for objects of class LoadGame
     */
    public LoadGame(int slot)
    {
        // initialise instance variables
        this.FILENAME = "saveFile"+slot+".txt";
        
    }

    // TODO: get a way to return a variables needed/ load them.
    public int getSeed(){return -1;} 
    
    private void parseFile(){
        
    }
}