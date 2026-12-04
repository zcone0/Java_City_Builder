package domainpackage.model.persistence;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

import domainpackage.MainGame;
import domainpackage.model.engine.MapGenerator;
import domainpackage.model.engine.NoiseGenerator;
import domainpackage.model.structure.structureColors;

import domainpackage.controller.GridController;
import domainpackage.controller.Point;

import domainpackage.view.MainScreen;


/**
 * Save everything here
 */
public class SaveGame
{
    // instance variables 
    private String FILENAMETXT;
    private String FILENAME;
    
    private MainScreen mainScreen;
    private MapGenerator mapGen;
    
    private GridController gridController;
    
    public SaveGame(MainScreen mainScreen){
        this.mainScreen = mainScreen;
        this.mapGen = mainScreen.getMapGenerator();
        
        gridController = mainScreen.getGridController();
    }
    
    public void saveAll(int slot){
        Path saveDirectory = SaveFiles.getSaveDirectory();
        try {
            Files.createDirectories(saveDirectory);
        } catch (IOException ex) {
            System.err.println("Failed to create save directory: " + ex.getMessage());
            return;
        }
        FILENAME = saveDirectory.resolve("saveFile" + slot).toString();
        FILENAMETXT = FILENAME+".txt";
        // Overwrite file
        deleteFile();
        
        if(saveScreen()){
            System.out.println("Saved screen.");
        }else{
            System.out.println("Failed to save screen.");
        }
        if(saveGrid(gridController.getGrid())){
            System.out.println("Saved grid.");
        }else{
            System.out.println("Failed to save grid.");
        }
        if(saveZoneStartMinutes(mainScreen.getZoneStartMinutes())){
            System.out.println("Saved zone growth progress.");
        }else{
            System.out.println("Failed to save zone growth progress.");
        }
    }
    
    public boolean saveScreen(){
        NoiseGenerator noiseGen = mapGen.getNoiseGenerator();
        long seed = noiseGen.getSeed();
        int chunksWide = mapGen.getChunksWide();
        int chunksHigh = mapGen.getChunksHigh();
        System.out.println(seed);
        
        saveItem("seed", Long.toString(seed));
        saveItem("chunksWide", Integer.toString(chunksWide));
        saveItem("chunksHigh", Integer.toString(chunksHigh));
        saveItem("money", Integer.toString(mainScreen.getMoney()));
        saveItem("elapsedGameMinutes", Long.toString(mainScreen.getElapsedGameMinutes()));
        return true;
    }
    
    public boolean saveGrid(Map<Point, structureColors> grid){
        try (
          OutputStream file = new FileOutputStream(FILENAME+".ser");
          OutputStream buffer = new BufferedOutputStream(file);
          ObjectOutput output = new ObjectOutputStream(buffer);
        ){
          output.writeObject(grid);
        }  
        catch(IOException ex){
          System.err.println("Failed to open grid save file: " + ex.getMessage());
          return false;
        }
        return true;
    }

    private boolean saveZoneStartMinutes(Map<Point, Long> zoneStartMinutes){
        try (
          OutputStream file = new FileOutputStream(FILENAME+"_zones.ser");
          OutputStream buffer = new BufferedOutputStream(file);
          ObjectOutput output = new ObjectOutputStream(buffer);
        ){
          output.writeObject(zoneStartMinutes);
        }
        catch(IOException ex){
          System.err.println("Failed to save zone growth progress: " + ex.getMessage());
          return false;
        }
        return true;
    }
    
    public void saveItem(String element, String value){
        try (PrintWriter out = new PrintWriter(new BufferedWriter(new FileWriter(FILENAMETXT, true)))) {
            out.println(element + " : "+ value);
    
            if (out.checkError()) {
                System.err.println("Failed to save to file.");
            }
        } catch (IOException ex) {
            System.err.println("Failed to open save file: " + ex.getMessage());
        }
    }
    
    private void deleteFile(){
        File myObj = new File(FILENAMETXT); 
        if (myObj.delete()) { 
          System.out.println("Deleted the file: " + myObj.getName());
        } else {
          System.out.println("Failed to delete the file.");
        } 
    }
}