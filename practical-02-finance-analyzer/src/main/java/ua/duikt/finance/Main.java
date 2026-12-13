package ua.duikt.finance;

import java.io.IOException;
import java.net.URI;
import java.nio.file.Path;
import java.util.List;

public final class Main {
    private static final URI DATA_URL = URI.create("https://informer.com.ua/dut/java/pr2.csv");
    private static final Path SAMPLE = Path.of("src", "main", "resources", "transactions_source.csv");

    private Main() {
    }

    public static void main(String[] args) {
        try {
            List<Transaction> transactions = loadTransactions(args);
            if (transactions.isEmpty()) {
                System.err.println("CSV не містить транзакцій.");
                return;
            }
            printReports(transactions);
        } catch (IOException | IllegalArgumentException exception) {
            System.err.println("Помилка читання даних: " + exception.getMessage());
        }
    }

    private static List<Transaction> loadTransactions(String[] args) throws IOException {
        if (args.length > 0 && args[0].startsWith("https://")) {
            return TransactionCSVReader.readTransactions(URI.create(args[0]));
        }
        if (args.length > 0) {
            return TransactionCSVReader.readTransactions(Path.of(args[0]));
        }
        try {
            return TransactionCSVReader.readTransactions(DATA_URL);
        } catch (IOException exception) {
            System.err.println("Не вдалося завантажити навчальний CSV; "
                    + "використовую локальний приклад: " + exception.getMessage());
            return TransactionCSVReader.readTransactions(SAMPLE);
        }
    }

    private static void printReports(List<Transaction> transactions) {
        String month = "01-2024";
        TransactionReportGenerator.printBalanceReport(
                TransactionAnalyzer.calculateTotalBalance(transactions));
        TransactionReportGenerator.printTransactionsCountByMonth(
                month, TransactionAnalyzer.countTransactionsByMonth(transactions, month));
        TransactionReportGenerator.printLargestAndSmallest(
                month,
                TransactionAnalyzer.findLargestExpense(transactions, month),
                TransactionAnalyzer.findSmallestExpense(transactions, month));
        TransactionReportGenerator.printTopExpensesReport(
                TransactionAnalyzer.findTopExpenses(transactions));
        TransactionReportGenerator.printExpenseBreakdown(
                TransactionAnalyzer.expensesByCategory(transactions),
                TransactionAnalyzer.expensesByMonth(transactions));
    }
}
