import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/** Отвечает за чтение и запись UTF-8 файлов. */
public final class FileService {
    private FileService() {
    }

    public static String readText(String fileName) throws IOException {
        return Files.readString(Path.of(fileName), StandardCharsets.UTF_8);
    }

    public static void writeText(String fileName, String content) throws IOException {
        Path path = Path.of(fileName);
        Path parent = path.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        Files.writeString(path, content, StandardCharsets.UTF_8);
    }

    public static String fileNameOnly(String path) {
        return Path.of(path).getFileName().toString();
    }
}
