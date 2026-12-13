import java.util.Locale;

/** Расчёт и форматирование статистики сжатия. */
public final class Statistics {
    private Statistics() {
    }

    public static String createReport(String inputFile, String outputFile,
                                      String original, String compressed) {
        long originalSize = characterCount(original);
        long compressedSize = characterCount(compressed);
        long savedCharacters = originalSize - compressedSize;
        double percentage = calculateSavedPercentage(originalSize, compressedSize);
        boolean expanded = compressedSize > originalSize;

        StringBuilder report = new StringBuilder();
        report.append("=== ОТЧЁТ О СЖАТИИ ===\n\n");
        report.append(String.format(Locale.ROOT, "Входной файл:       %s (%d симв.)%n",
                FileService.fileNameOnly(inputFile), originalSize));
        report.append(String.format(Locale.ROOT, "Выходной файл:      %s (%d симв.)%n",
                FileService.fileNameOnly(outputFile), compressedSize));
        report.append(String.format(Locale.ROOT, "Разница:            %d симв. (%+.2f%%)%n",
                savedCharacters, percentage));
        report.append("Статус:             ").append(expanded ? "ПРЕДУПРЕЖДЕНИЕ" : "УСПЕШНО").append('\n');
        if (expanded) {
            report.append("Внимание: после сжатия файл стал больше исходного.\n");
        } else if (originalSize == 0) {
            report.append("Пустой файл обработан корректно.\n");
        }
        return report.toString();
    }

    public static long characterCount(String value) {
        return value.codePointCount(0, value.length());
    }

    public static double calculateSavedPercentage(long originalSize, long compressedSize) {
        if (originalSize == 0) {
            return 0.0;
        }
        return ((double) (originalSize - compressedSize) / originalSize) * 100.0;
    }
}
