import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;
import java.util.stream.Collectors;

/** Автоматическая проверка тестовых файлов проекта. */
public final class ProjectTests {
    private ProjectTests() {
    }

    public static void runAll() throws IOException {
        int passed = 0;
        int failed = 0;
        List<String> failures = new ArrayList<>();

        List<Path> caseDirectories = listDirectories(Path.of("tests", "cases"));
        for (Path caseDirectory : caseDirectories) {
            String caseName = caseDirectory.getFileName().toString();
            try {
                runValidCase(caseDirectory);
                passed++;
                System.out.println("[УСПЕХ] " + caseName);
            } catch (Exception exception) {
                failed++;
                failures.add(caseName + ": " + exception.getMessage());
                System.out.println("[ОШИБКА] " + caseName + " — " + exception.getMessage());
            }
        }

        List<Path> invalidFiles = listFiles(Path.of("tests", "invalid"));
        for (Path invalidFile : invalidFiles) {
            String caseName = invalidFile.getFileName().toString();
            try {
                runInvalidCase(invalidFile);
                passed++;
                System.out.println("[УСПЕХ] " + caseName + " (ошибка обнаружена)");
            } catch (Exception exception) {
                failed++;
                failures.add(caseName + ": " + exception.getMessage());
                System.out.println("[ОШИБКА] " + caseName + " — " + exception.getMessage());
            }
        }

        runStatisticsChecks();
        passed++;
        System.out.println("[УСПЕХ] проверка статистики");

        System.out.println();
        System.out.println("ИТОГ: " + passed + " успешно, " + failed + " с ошибками.");
        if (!failures.isEmpty()) {
            throw new IllegalStateException("Некоторые тесты не пройдены: " + String.join("; ", failures));
        }
    }

    private static void runValidCase(Path directory) throws IOException {
        String input = readCaseFile(directory.resolve("input.txt"));
        String expectedCompressed = readCaseFile(directory.resolve("expected_compressed.txt"));
        String expectedRestored = readCaseFile(directory.resolve("expected_restored.txt"));

        String actualCompressed = RleCodec.compress(input);
        assertEquals(expectedCompressed, actualCompressed, "результат сжатия");

        String actualRestored = RleCodec.decompress(expectedCompressed);
        assertEquals(expectedRestored, actualRestored, "результат распаковки");
        assertEquals(input, actualRestored, "проверка полного цикла");
    }

    private static void runInvalidCase(Path file) throws IOException {
        String invalidContent = readCaseFile(file);
        try {
            RleCodec.decompress(invalidContent);
        } catch (IllegalArgumentException expected) {
            if (expected.getMessage() == null || expected.getMessage().isBlank()) {
                throw new AssertionError("Сообщение об ошибке пустое.");
            }
            return;
        }
        throw new AssertionError("Повреждённая строка была принята без ошибки.");
    }

    private static void runStatisticsChecks() {
        double saved = Statistics.calculateSavedPercentage(100, 75);
        if (Math.abs(saved - 25.0) > 0.0001) {
            throw new AssertionError("Неверный расчёт процента экономии: " + saved);
        }
        double expanded = Statistics.calculateSavedPercentage(6, 12);
        if (Math.abs(expanded + 100.0) > 0.0001) {
            throw new AssertionError("Неверный расчёт при увеличении размера: " + expanded);
        }
        if (Statistics.calculateSavedPercentage(0, 0) != 0.0) {
            throw new AssertionError("Неверная обработка пустого файла.");
        }
        String expandedReport = Statistics.createReport(
                "input.txt", "output.txt", "abcdef", RleCodec.compress("abcdef"));
        if (!expandedReport.contains("ПРЕДУПРЕЖДЕНИЕ")
                || !expandedReport.contains("Внимание:")) {
            throw new AssertionError("Отчёт не предупреждает об увеличении размера.");
        }
    }

    private static List<Path> listDirectories(Path directory) throws IOException {
        if (!Files.isDirectory(directory)) {
            throw new IOException("Не найдена папка с тестами: " + directory);
        }
        try (Stream<Path> paths = Files.list(directory)) {
            return paths.filter(Files::isDirectory).sorted(Comparator.comparing(Path::toString)).collect(Collectors.toList());
        }
    }

    private static List<Path> listFiles(Path directory) throws IOException {
        if (!Files.isDirectory(directory)) {
            throw new IOException("Не найдена папка с некорректными примерами: " + directory);
        }
        try (Stream<Path> paths = Files.list(directory)) {
            return paths.filter(Files::isRegularFile).sorted(Comparator.comparing(Path::toString)).collect(Collectors.toList());
        }
    }

    private static String readCaseFile(Path file) throws IOException {
        return Files.readString(file, StandardCharsets.UTF_8);
    }

    private static void assertEquals(String expected, String actual, String description) {
        if (!expected.equals(actual)) {
            throw new AssertionError(description + ": ожидалось [" + printable(expected)
                    + "], получено [" + printable(actual) + "]");
        }
    }

    private static String printable(String value) {
        return value.replace("\\", "\\\\")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }
}
