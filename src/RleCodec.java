import java.util.Locale;

/** Кодек RLE: преобразует текст в компактную запись и обратно без потери данных. */
public final class RleCodec {
    private RleCodec() {
        // Утилитарный класс: экземпляры не нужны.
    }

    /** Сжимает последовательности одинаковых Unicode-символов. */
    public static String compress(String input) {
        if (input == null) {
            throw new IllegalArgumentException("Входной текст не может быть null.");
        }
        if (input.isEmpty()) {
            return "";
        }

        int[] codePoints = input.codePoints().toArray();
        StringBuilder result = new StringBuilder();
        int index = 0;

        while (index < codePoints.length) {
            int current = codePoints[index];
            int count = 1;
            while (index + count < codePoints.length && codePoints[index + count] == current) {
                count++;
            }

            result.append(count);
            result.append(escapeCharacter(current));
            index += count;
        }
        return result.toString();
    }

    /** Распаковывает строку RLE. Некорректный формат приводит к понятной ошибке. */
    public static String decompress(String encoded) {
        if (encoded == null) {
            throw new IllegalArgumentException("Сжатая строка не может быть null.");
        }
        if (encoded.isEmpty()) {
            return "";
        }

        StringBuilder result = new StringBuilder();
        int index = 0;
        long restoredCharacters = 0;

        while (index < encoded.length()) {
            int countStart = index;
            while (index < encoded.length() && isAsciiDigit(encoded.charAt(index))) {
                index++;
            }

            if (countStart == index) {
                throw formatError(index, "ожидалось число повторений");
            }

            String countText = encoded.substring(countStart, index);
            if (countText.length() > 1 && countText.charAt(0) == '0') {
                throw formatError(countStart, "число повторений не должно начинаться с нуля");
            }

            int count;
            try {
                count = Integer.parseInt(countText);
            } catch (NumberFormatException exception) {
                throw formatError(countStart, "слишком большое число повторений");
            }
            if (count <= 0) {
                throw formatError(countStart, "число повторений должно быть больше нуля");
            }
            if (index >= encoded.length()) {
                throw formatError(countStart, "после числа повторений отсутствует символ");
            }

            DecodedCharacter decoded;
            if (encoded.charAt(index) == '\\') {
                decoded = decodeEscape(encoded, index);
            } else {
                int codePoint = encoded.codePointAt(index);
                decoded = new DecodedCharacter(codePoint, index + Character.charCount(codePoint));
            }

            restoredCharacters += count;
            if (restoredCharacters > Integer.MAX_VALUE) {
                throw formatError(countStart, "результат слишком велик для обработки");
            }

            for (int repeat = 0; repeat < count; repeat++) {
                result.appendCodePoint(decoded.codePoint);
            }
            index = decoded.nextIndex;
        }
        return result.toString();
    }

    /** Кодирует один символ, чтобы цифры и служебные символы не путались с количеством. */
    private static String escapeCharacter(int codePoint) {
        if (codePoint >= '0' && codePoint <= '9') {
            return "\\" + new String(Character.toChars(codePoint));
        }
        if (codePoint == '\\') {
            return "\\\\";
        }
        if (codePoint == '\n') {
            return "\\n";
        }
        if (codePoint == '\r') {
            return "\\r";
        }
        if (codePoint == '\t') {
            return "\\t";
        }
        if (Character.isISOControl(codePoint)) {
            return String.format(Locale.ROOT, "\\u{%X}", codePoint);
        }
        return new String(Character.toChars(codePoint));
    }

    /** Разбирает экранированный символ и возвращает позицию после него. */
    private static DecodedCharacter decodeEscape(String text, int slashIndex) {
        int markerIndex = slashIndex + 1;
        if (markerIndex >= text.length()) {
            throw formatError(slashIndex, "незавершённая escape-последовательность");
        }

        char marker = text.charAt(markerIndex);
        if (marker >= '0' && marker <= '9') {
            return new DecodedCharacter(marker, markerIndex + 1);
        }
        if (marker == '\\') {
            return new DecodedCharacter('\\', markerIndex + 1);
        }
        if (marker == 'n') {
            return new DecodedCharacter('\n', markerIndex + 1);
        }
        if (marker == 'r') {
            return new DecodedCharacter('\r', markerIndex + 1);
        }
        if (marker == 't') {
            return new DecodedCharacter('\t', markerIndex + 1);
        }
        if (marker == 'u') {
            return decodeUnicodeEscape(text, slashIndex);
        }
        throw formatError(slashIndex, "неизвестная escape-последовательность: \\" + marker);
    }

    /** Разбирает управляющий символ в формате \\u{HEX}. */
    private static DecodedCharacter decodeUnicodeEscape(String text, int slashIndex) {
        int openBrace = slashIndex + 2;
        if (openBrace >= text.length() || text.charAt(openBrace) != '{') {
            throw formatError(slashIndex, "ожидался формат \\u{HEX}");
        }
        int closeBrace = text.indexOf('}', openBrace + 1);
        if (closeBrace < 0 || closeBrace == openBrace + 1) {
            throw formatError(slashIndex, "некорректная Unicode escape-последовательность");
        }

        String hex = text.substring(openBrace + 1, closeBrace);
        int codePoint;
        try {
            codePoint = Integer.parseInt(hex, 16);
        } catch (NumberFormatException exception) {
            throw formatError(slashIndex, "в Unicode escape-последовательности ожидалось HEX-число");
        }
        if (!Character.isValidCodePoint(codePoint)
                || (codePoint >= Character.MIN_SURROGATE && codePoint <= Character.MAX_SURROGATE)) {
            throw formatError(slashIndex, "недопустимый Unicode-код символа");
        }
        return new DecodedCharacter(codePoint, closeBrace + 1);
    }

    /** Проверяет, является ли символ ASCII-цифрой. */
    private static boolean isAsciiDigit(char value) {
        return value >= '0' && value <= '9';
    }

    /** Формирует сообщение об ошибке с позицией в сжатой строке. */
    private static IllegalArgumentException formatError(int index, String message) {
        return new IllegalArgumentException("Ошибка формата в позиции " + index + ": " + message + ".");
    }

    /** Внутренний результат разбора одного символа. */
    private static final class DecodedCharacter {
        private final int codePoint;
        private final int nextIndex;

        private DecodedCharacter(int codePoint, int nextIndex) {
            this.codePoint = codePoint;
            this.nextIndex = nextIndex;
        }
    }
}
