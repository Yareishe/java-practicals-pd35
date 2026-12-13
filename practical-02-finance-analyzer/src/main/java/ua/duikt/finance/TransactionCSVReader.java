package ua.duikt.finance;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Reads UTF-8 CSV rows in the form date,amount,description[,category]. */
public abstract class TransactionCSVReader {
    private static final List<DateTimeFormatter> DATE_FORMATS = List.of(
            DateTimeFormatter.ISO_LOCAL_DATE,
            DateTimeFormatter.ofPattern("dd-MM-yyyy"),
            DateTimeFormatter.ofPattern("d-M-yyyy")
    );

    private TransactionCSVReader() {
    }

    public static List<Transaction> readTransactions(Path file) throws IOException {
        try (var reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            return readRows(reader);
        }
    }

    public static List<Transaction> readTransactions(URI source) throws IOException {
        try (var input = source.toURL().openStream();
             var reader = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8))) {
            return readRows(reader);
        }
    }

    private static List<Transaction> readRows(BufferedReader reader) throws IOException {
        List<Transaction> transactions = new ArrayList<>();
        String line;
        int lineNumber = 0;

        while ((line = reader.readLine()) != null) {
            lineNumber++;
            if (line.isBlank()) {
                continue;
            }

            List<String> fields = parseCsvLine(line);
            if (lineNumber == 1 && !fields.isEmpty()
                    && fields.get(0).strip().equalsIgnoreCase("date")) {
                continue;
            }
            if (fields.size() < 3 || fields.size() > 4) {
                throw new IOException("Некоректний CSV у рядку " + lineNumber
                        + ": очікується 3 або 4 поля");
            }

            try {
                LocalDate date = parseDate(fields.get(0).strip());
                BigDecimal amount = new BigDecimal(fields.get(1).strip().replace(',', '.'));
                String description = fields.get(2).strip();
                String category = fields.size() == 4 && !fields.get(3).isBlank()
                        ? fields.get(3).strip()
                        : inferCategory(description);
                transactions.add(new Transaction(date, amount, description, category));
            } catch (RuntimeException exception) {
                throw new IOException("Помилка в CSV у рядку " + lineNumber + ": "
                        + exception.getMessage(), exception);
            }
        }
        return List.copyOf(transactions);
    }

    private static LocalDate parseDate(String value) {
        for (DateTimeFormatter format : DATE_FORMATS) {
            try {
                return LocalDate.parse(value, format);
            } catch (DateTimeParseException ignored) {
                // Try the next supported date format.
            }
        }
        throw new IllegalArgumentException("дата має бути yyyy-MM-dd або dd-MM-yyyy: " + value);
    }

    private static List<String> parseCsvLine(String line) throws IOException {
        List<String> fields = new ArrayList<>();
        StringBuilder field = new StringBuilder();
        boolean quoted = false;

        for (int index = 0; index < line.length(); index++) {
            char character = line.charAt(index);
            if (character == '"') {
                if (quoted && index + 1 < line.length() && line.charAt(index + 1) == '"') {
                    field.append('"');
                    index++;
                } else {
                    quoted = !quoted;
                }
            } else if (character == ',' && !quoted) {
                fields.add(field.toString());
                field.setLength(0);
            } else {
                field.append(character);
            }
        }

        if (quoted) {
            throw new IOException("незакрита лапка у CSV");
        }
        fields.add(field.toString());
        return fields;
    }

    private static String inferCategory(String description) {
        String text = description.toLowerCase(Locale.ROOT);
        if (containsAny(text, "зарплат", "дохід", "salary", "фріланс", "фриланс", "авторськ", "премія")) {
            return "Дохід";
        }
        if (containsAny(text, "кафе", "кав'яр", "ресторан", "сільпо", "продукт", "супермаркет", "їжа")) {
            return "Харчування";
        }
        if (containsAny(text, "оренд", "комунал")) {
            return "Житло";
        }
        if (containsAny(text, "таксі", "транспорт", "метро", "бензин")) {
            return "Транспорт";
        }
        if (containsAny(text, "аптек", "лікар")) {
            return "Здоров’я";
        }
        if (containsAny(text, "подарунк", "прикраси")) {
            return "Подарунки";
        }
        if (text.contains("кінотеатр")) {
            return "Дозвілля";
        }
        return "Інше";
    }

    private static boolean containsAny(String text, String... fragments) {
        for (String fragment : fragments) {
            if (text.contains(fragment)) {
                return true;
            }
        }
        return false;
    }
}
