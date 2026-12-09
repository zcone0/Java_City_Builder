package domainpackage.model.persistence;

import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class SaveFilesTest {
    @Test
    public void saveAvailabilityRequiresMetadataAndGridFiles() throws IOException {
        String originalUserHome = System.getProperty("user.home");
        Path testHome = Files.createTempDirectory(Path.of("target"), "save-availability-test-");
        Path saveDirectory = testHome.resolve("EquiCity");
        int testSlot = 987654;
        Path metadataFile = saveDirectory.resolve("saveFile" + testSlot + ".txt");
        Path gridFile = saveDirectory.resolve("saveFile" + testSlot + ".ser");
        try {
            System.setProperty("user.home", testHome.toString());
            Files.createDirectories(saveDirectory);
            LoadGame loadGame = new LoadGame();

            assertFalse(loadGame.hasSave(testSlot));
            Files.createFile(metadataFile);
            assertFalse(loadGame.hasSave(testSlot));
            Files.createFile(gridFile);
            assertTrue(loadGame.hasSave(testSlot));
            Files.delete(gridFile);
            assertFalse(loadGame.hasSave(testSlot));
        } finally {
            if (originalUserHome == null) {
                System.clearProperty("user.home");
            } else {
                System.setProperty("user.home", originalUserHome);
            }
            Files.deleteIfExists(metadataFile);
            Files.deleteIfExists(gridFile);
            Files.deleteIfExists(saveDirectory);
            Files.deleteIfExists(testHome);
        }
    }
    @Test
    public void loadsFromUserDataDirectoryAndFallsBackToLegacyLocation() throws IOException {
        String originalUserHome = System.getProperty("user.home");
        Path testHome = Files.createTempDirectory(Path.of("target"), "save-files-test-");
        Path saveDirectory = testHome.resolve("EquiCity");
        Path metadataFile = saveDirectory.resolve("saveFile1.txt");
        try {
            System.setProperty("user.home", testHome.toString());
            Files.createDirectories(saveDirectory);
            Files.createFile(metadataFile);

            assertEquals(saveDirectory.resolve("saveFile1.ser").toFile(),
                    SaveFiles.getFileForLoading(1, ".ser"));

            Files.delete(metadataFile);
            assertEquals(new File("saveFile2.ser"), SaveFiles.getFileForLoading(2, ".ser"));
        } finally {
            if (originalUserHome == null) {
                System.clearProperty("user.home");
            } else {
                System.setProperty("user.home", originalUserHome);
            }
            Files.deleteIfExists(metadataFile);
            Files.deleteIfExists(saveDirectory);
            Files.deleteIfExists(testHome);
        }
    }
}