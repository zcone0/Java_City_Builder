package domainpackage.model.persistence;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

final class SaveFiles {
    private SaveFiles() {
    }

    static Path getSaveDirectory() {
        return Path.of(System.getProperty("user.home"), "EquiCity");
    }

    static File getFileForLoading(int slot, String suffix) {
        Path saveDirectory = getSaveDirectory();
        Path userSaveMetadata = saveDirectory.resolve("saveFile" + slot + ".txt");
        Path directory = Files.exists(userSaveMetadata) ? saveDirectory : Path.of("");
        return directory.resolve("saveFile" + slot + suffix).toFile();
    }
}