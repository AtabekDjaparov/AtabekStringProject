import java.io.IOException;

/** Точка входа приложения «Без потерь». */
public class Main {
    private static final String VERSION = "1.0";

    public static void main(String[] args) {
        if (args.length == 0 || isHelpCommand(args[0])) {
            printUsage();
            return;
        }

        try {
            switch (args[0].toLowerCase()) {
                case "compress":
                case "сжать":
                    handleCompression(args);
                    break;
                case "decompress":
                case "распаковать":
                    handleDecompression(args);
                    break;
                case "test":
                case "тест":
                    ProjectTests.runAll();
                    break;
                default:
                    System.err.println("Неизвестная команда: " + args[0]);
                    printUsage();
                    System.exit(2);
            }
        } catch (IOException exception) {
            System.err.println("Ошибка работы с файлом: " + exception.getMessage());
            System.exit(1);
        } catch (IllegalArgumentException exception) {
            System.err.println("Не удалось выполнить операцию: " + exception.getMessage());
            System.exit(1);
        }
    }

    private static boolean isHelpCommand(String command) {
        return command.equalsIgnoreCase("help")
                || command.equalsIgnoreCase("--help")
                || command.equalsIgnoreCase("-h");
    }

    private static void handleCompression(String[] args) throws IOException {
        if (args.length < 3 || args.length > 4) {
            printUsage();
            throw new IllegalArgumentException("Для сжатия укажите входной и выходной файлы.");
        }

        String inputFile = args[1];
        String outputFile = args[2];
        String original = FileService.readText(inputFile);
        String compressed = RleCodec.compress(original);
        FileService.writeText(outputFile, compressed);

        String report = Statistics.createReport(inputFile, outputFile, original, compressed);
        System.out.println(report);
        if (args.length == 4) {
            FileService.writeText(args[3], report);
            System.out.println("Отчёт сохранён: " + args[3]);
        }
    }

    private static void handleDecompression(String[] args) throws IOException {
        if (args.length != 3) {
            printUsage();
            throw new IllegalArgumentException("Для распаковки укажите сжатый и выходной файлы.");
        }

        String encoded = FileService.readText(args[1]);
        String restored;
        try {
            restored = RleCodec.decompress(encoded);
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException("Сжатый файл повреждён. " + exception.getMessage());
        }
        FileService.writeText(args[2], restored);
        System.out.println("Распаковка завершена успешно.");
        System.out.println("Входной файл:  " + args[1]);
        System.out.println("Выходной файл: " + args[2]);
        System.out.println("Восстановлено символов: " + Statistics.characterCount(restored));
    }

    private static void printUsage() {
        System.out.println("Без потерь — компрессор и декомпрессор текста, версия " + VERSION);
        System.out.println();
        System.out.println("Использование:");
        System.out.println("  java Main compress <исходный.txt> <сжатый.txt> [отчёт.txt]");
        System.out.println("  java Main decompress <сжатый.txt> <восстановленный.txt>");
        System.out.println("  java Main test");
        System.out.println("  java Main help");
    }
}
