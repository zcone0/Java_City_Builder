package domainpackage.controller;

import java.util.Map;
import java.util.HashMap;

import domainpackage.model.structure.structureColors;


/**
 * GridController
 *
 */
public class GridController
{
    // instance variables 
    private final Map<Point, structureColors> grid;
    
    /**
     * Constructor for objects of class GridController
     */
    public GridController(){
        this(new HashMap<>());
    }
    
    public GridController(Map<Point, structureColors> grid){
        this.grid = grid;
    }
    
    public Map<Point, structureColors> getGrid(){return grid;}
    
    public boolean createTile(int x, int y, structureColors structEnum){
        structureColors tileOcc = grid.get(new Point(x, y));
        if(tileOcc == null){
            grid.put(new Point(x, y), structEnum);
        }
        else{
            System.out.println("Tile ("+x+", "+y+") is occupied with a "+tileOcc);
            return false; // tile occupied
        }
        return true;
        // do other stuff?
    }
}