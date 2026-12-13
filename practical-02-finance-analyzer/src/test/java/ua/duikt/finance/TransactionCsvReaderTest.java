package ua.duikt.finance;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TransactionCsvReaderTest {
    @TempDir
    Path temp;

    @Test
    void readsUtf8CsvWithOptionalCategoryAndQuotedComma() throws Exception {
        Path csv = temp.resolve("transactions.csv");
        Files.writeString(csv,
                "date,amount,description,category\n2024-01-02,-12.50,\"Кафе, центр\",Їжа\n",
                StandardCharsets.UTF_8);

        var transactions = TransactionCSVReader.readTransactions(csv);
        assertEquals(1, transactions.size());
        assertEquals("Кафе, центр", transactions.get(0).getDescription());
        assertEquals("Їжа", transactions.get(0).getCategory());
    }

    @Test
    void readsThreeColumnCsvAndInfersCategory() throws Exception {
        Path csv = temp.resolve("legacy.csv");
        Files.writeString(csv, "02-01-2024,-100.00,Супермаркет\n", StandardCharsets.UTF_8);

        var transaction = TransactionCSVReader.readTransactions(csv).get(0);
        assertEquals("Харчування", transaction.getCategory());
        assertEquals("2024-01-02", transaction.getDate().toString());
    }
}
