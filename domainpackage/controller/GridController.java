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
    
    public boolean createTile(int x, int y, structureColors structEnum, boolean replace){
        structureColors tileOcc = grid.get(new Point(x, y));
        if(tileOcc == null || replace){
            grid.put(new Point(x, y), structEnum);
            return true;
        }
        else{
            System.out.println("Tile ("+x+", "+y+") is occupied with a "+tileOcc);
            return false; // tile occupied
        }
        // do other stuff?
    }
}