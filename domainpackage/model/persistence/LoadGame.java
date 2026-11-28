package domainpackage.model.persistence;

import java.io.*;
import java.util.*;

/**
 * Loading the game!
 */
public class LoadGame
{
    public Optional<SaveData> load(int slot) {
        File file = new File("saveFile" + slot + ".txt");
        if (!file.exists()) return Optional.empty();
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            Map<String, String> values = new HashMap<>();
            
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                int i = line.indexOf(" : ");
                if (i > 0) values.put(line.substring(0, i).trim(), line.substring(i + 3).trim());
            }
            return Optional.of(new SaveData(
                Long.parseLong(values.get("seed")),
                Integer.parseInt(values.get("chunksWide")),
                Integer.parseInt(values.get("chunksHigh"))));
        } catch (IOException | NumberFormatException e) {
            System.err.println("Load failed: " + e);
            return Optional.empty();
        }
    }
}