import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class JsonParser {
    private String input;
    private int position;

    public Object parse(String json) {
        input = json;
        position = 0;
        skipWhitespace();
        Object value = parseValue();
        skipWhitespace();
        if (position != input.length()) {
            throw new IllegalArgumentException("Лишние символы в JSON на позиции " + position);
        }
        return value;
    }

    private Object parseValue() {
        skipWhitespace();
        if (position >= input.length()) {
            throw new IllegalArgumentException("Неожиданный конец JSON");
        }

        char current = input.charAt(position);
        if (current == '{') {
            return parseObject();
        }
        if (current == '[') {
            return parseArray();
        }
        if (current == '"') {
            return parseString();
        }
        if (current == 't') {
            expectKeyword("true");
            return Boolean.TRUE;
        }
        if (current == 'f') {
            expectKeyword("false");
            return Boolean.FALSE;
        }
        if (current == 'n') {
            expectKeyword("null");
            return null;
        }
        return parseNumber();
    }

    private Map<String, Object> parseObject() {
        Map<String, Object> object = new LinkedHashMap<>();
        expect('{');
        skipWhitespace();

        if (peek('}')) {
            expect('}');
            return object;
        }

        while (true) {
            skipWhitespace();
            String key = parseString();
            skipWhitespace();
            expect(':');
            skipWhitespace();
            object.put(key, parseValue());
            skipWhitespace();

            if (peek('}')) {
                expect('}');
                return object;
            }

            expect(',');
        }
    }

    private List<Object> parseArray() {
        List<Object> array = new ArrayList<>();
        expect('[');
        skipWhitespace();

        if (peek(']')) {
            expect(']');
            return array;
        }

        while (true) {
            array.add(parseValue());
            skipWhitespace();

            if (peek(']')) {
                expect(']');
                return array;
            }

            expect(',');
            skipWhitespace();
        }
    }

    private String parseString() {
        expect('"');
        StringBuilder builder = new StringBuilder();

        while (position < input.length()) {
            char current = input.charAt(position++);
            if (current == '"') {
                return builder.toString();
            }

            if (current == '\\') {
                if (position >= input.length()) {
                    throw new IllegalArgumentException("Некорректная escape-последовательность");
                }

                char escaped = input.charAt(position++);
                switch (escaped) {
                    case '"':
                    case '\\':
                    case '/':
                        builder.append(escaped);
                        break;
                    case 'b':
                        builder.append('\b');
                        break;
                    case 'f':
                        builder.append('\f');
                        break;
                    case 'n':
                        builder.append('\n');
                        break;
                    case 'r':
                        builder.append('\r');
                        break;
                    case 't':
                        builder.append('\t');
                        break;
                    case 'u':
                        builder.append(parseUnicode());
                        break;
                    default:
                        throw new IllegalArgumentException("Неизвестная escape-последовательность: \\" + escaped);
                }
            } else {
                builder.append(current);
            }
        }

        throw new IllegalArgumentException("Строка JSON не закрыта");
    }

    private char parseUnicode() {
        if (position + 4 > input.length()) {
            throw new IllegalArgumentException("Некорректная unicode-последовательность");
        }

        String hex = input.substring(position, position + 4);
        position += 4;
        return (char) Integer.parseInt(hex, 16);
    }

    private Number parseNumber() {
        int start = position;

        if (peek('-')) {
            position++;
        }

        while (position < input.length() && Character.isDigit(input.charAt(position))) {
            position++;
        }

        boolean isFractional = false;
        if (peek('.')) {
            isFractional = true;
            position++;
            while (position < input.length() && Character.isDigit(input.charAt(position))) {
                position++;
            }
        }

        if (peek('e') || peek('E')) {
            isFractional = true;
            position++;
            if (peek('+') || peek('-')) {
                position++;
            }
            while (position < input.length() && Character.isDigit(input.charAt(position))) {
                position++;
            }
        }

        String number = input.substring(start, position);
        if (number.isEmpty() || "-".equals(number)) {
            throw new IllegalArgumentException("Некорректное число в JSON");
        }

        return isFractional ? Double.parseDouble(number) : Long.parseLong(number);
    }

    private void expectKeyword(String keyword) {
        if (!input.startsWith(keyword, position)) {
            throw new IllegalArgumentException("Ожидалось значение " + keyword + " на позиции " + position);
        }
        position += keyword.length();
    }

    private void expect(char expected) {
        if (position >= input.length() || input.charAt(position) != expected) {
            throw new IllegalArgumentException("Ожидался символ '" + expected + "' на позиции " + position);
        }
        position++;
    }

    private boolean peek(char expected) {
        return position < input.length() && input.charAt(position) == expected;
    }

    private void skipWhitespace() {
        while (position < input.length() && Character.isWhitespace(input.charAt(position))) {
            position++;
        }
    }
}
