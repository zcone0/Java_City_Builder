package domainpackage.model.persistence;

import java.io.*;
import java.util.*;

import domainpackage.model.structure.structureColors;

import domainpackage.controller.GridController;
import domainpackage.controller.Point;

/**
 * Loading the game!
 */
public class LoadGame
{
    public boolean hasSave(int slot) {
        return SaveFiles.getFileForLoading(slot, ".txt").isFile()
                && SaveFiles.getFileForLoading(slot, ".ser").isFile();
    }

    public Optional<SaveData> load(int slot) {
        File file = SaveFiles.getFileForLoading(slot, ".txt");
        if (!file.exists()) return Optional.empty();
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            Map<String, String> values = new HashMap<>();
            
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                int i = line.indexOf(" : ");
                if (i > 0) values.put(line.substring(0, i).trim(), line.substring(i + 3).trim());
            }

            Map<Point, structureColors> grid = loadGrid(slot);
            if (grid == null) {
                return Optional.empty();
            }
            Map<Point, Long> zoneStartMinutes = loadZoneStartMinutes(slot);

            int chunksWide = Integer.parseInt(values.get("chunksWide"));
            int chunksHigh = Integer.parseInt(values.get("chunksHigh"));
            return Optional.of(new SaveData(
                Long.parseLong(values.get("seed")),
                chunksWide,
                chunksHigh,
                grid,
                Integer.parseInt(values.getOrDefault("money", "5000")),
                Long.parseLong(values.getOrDefault("elapsedGameMinutes", "0")),
                zoneStartMinutes));
        } catch (IOException | NumberFormatException e) {
            System.err.println("Load failed: " + e);
            return Optional.empty();
        }
    }

    public Map<Point, structureColors> loadGrid(int slot){
        try(
            InputStream file = new FileInputStream(SaveFiles.getFileForLoading(slot, ".ser"));
            InputStream buffer = new BufferedInputStream(file);
            ObjectInput input = new ObjectInputStream (buffer);
        ){
            //deserialize the List
            Map<Point, structureColors> recoveredMap = (Map<Point, structureColors>)input.readObject();
            //display its data
            for(Point i : recoveredMap.keySet()){
                System.out.println("key: " + i + " value: " + recoveredMap.get(i));
            }
            return recoveredMap;
        }
        catch(ClassNotFoundException ex){
            System.err.println("Cannot perform input, Class not found: " + ex);
        }
        catch(IOException ex){
            System.err.println("Cannot perform input: " + ex);
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    private Map<Point, Long> loadZoneStartMinutes(int slot){
        File zoneFile = SaveFiles.getFileForLoading(slot, "_zones.ser");
        if (!zoneFile.exists()) {
            return new HashMap<>();
        }
        try(
            InputStream file = new FileInputStream(zoneFile);
            InputStream buffer = new BufferedInputStream(file);
            ObjectInput input = new ObjectInputStream(buffer);
        ){
            return (Map<Point, Long>) input.readObject();
        }
        catch(ClassNotFoundException | IOException ex){
            System.err.println("Cannot load zone growth progress: " + ex.getMessage());
            return new HashMap<>();
        }
    }
}