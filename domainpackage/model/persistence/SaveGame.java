package domainpackage.model.persistence;

import java.io.*;
import java.util.*;

import domainpackage.MainGame;
import domainpackage.model.engine.MapGenerator;
import domainpackage.model.engine.NoiseGenerator;

import domainpackage.controller.GridController;

import domainpackage.view.MainScreen;


/**
 * Save everything here
 */
public class SaveGame
{
    // instance variables 
    private String FILENAME;
    
    private MainScreen mainScreen;
    private MapGenerator mapGen;
    
    public SaveGame(MainScreen mainScreen){
        this.mainScreen = mainScreen;
        this.mapGen = mainScreen.getMapGenerator();
    }
    
    public void saveAll(int slot){
        FILENAME = "saveFile"+slot+".txt";
        // Overwrite file
        deleteFile();
        
        if(saveScreen()){
            System.out.println("Saved screen.");
        }else{
            System.out.println("Failed to save screen.");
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
        return true;
    }
    
    public boolean saveGrid(){
        
        return true;
    }
    
    public void saveItem(String element, String value){
        try (PrintWriter out = new PrintWriter(new BufferedWriter(new FileWriter(FILENAME, true)))) {
            out.println(element + " : "+ value);
    
            if (out.checkError()) {
                System.err.println("Failed to save to file.");
            }
        } catch (IOException ex) {
            System.err.println("Failed to open save file: " + ex.getMessage());
        }
    }
    
    private void deleteFile(){
        File myObj = new File(FILENAME); 
        if (myObj.delete()) { 
          System.out.println("Deleted the file: " + myObj.getName());
        } else {
          System.out.println("Failed to delete the file.");
        } 
    }
}