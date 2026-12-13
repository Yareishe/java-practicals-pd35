package ua.duikt.finance;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

/** Calculates balance, month counts and expense summaries from transactions. */
public abstract class TransactionAnalyzer {
    private static final DateTimeFormatter MONTH_FORMAT = DateTimeFormatter.ofPattern("MM-yyyy");

    private TransactionAnalyzer() {
    }

    public static BigDecimal calculateTotalBalance(List<Transaction> transactions) {
        return transactions.stream()
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public static int countTransactionsByMonth(List<Transaction> transactions, String monthYear) {
        YearMonth month = parseMonth(monthYear);
        return (int) transactions.stream()
                .filter(transaction -> YearMonth.from(transaction.getDate()).equals(month))
                .count();
    }

    public static List<Transaction> findTopExpenses(List<Transaction> transactions) {
        return transactions.stream()
                .filter(TransactionAnalyzer::isExpense)
                .sorted(Comparator.comparing(Transaction::getAmount))
                .limit(10)
                .toList();
    }

    public static Transaction findLargestExpense(List<Transaction> transactions, String monthYear) {
        YearMonth month = parseMonth(monthYear);
        return transactions.stream()
                .filter(transaction -> isExpenseIn(transaction, month))
                .min(Comparator.comparing(Transaction::getAmount))
                .orElse(null);
    }

    public static Transaction findSmallestExpense(List<Transaction> transactions, String monthYear) {
        YearMonth month = parseMonth(monthYear);
        return transactions.stream()
                .filter(transaction -> isExpenseIn(transaction, month))
                .max(Comparator.comparing(Transaction::getAmount))
                .orElse(null);
    }

    public static Map<String, BigDecimal> expensesByCategory(List<Transaction> transactions) {
        return transactions.stream()
                .filter(TransactionAnalyzer::isExpense)
                .collect(Collectors.groupingBy(
                        Transaction::getCategory,
                        TreeMap::new,
                        Collectors.mapping(
                                transaction -> transaction.getAmount().abs(),
                                Collectors.reducing(BigDecimal.ZERO, BigDecimal::add))));
    }

    public static Map<YearMonth, BigDecimal> expensesByMonth(List<Transaction> transactions) {
        return transactions.stream()
                .filter(TransactionAnalyzer::isExpense)
                .collect(Collectors.groupingBy(
                        transaction -> YearMonth.from(transaction.getDate()),
                        TreeMap::new,
                        Collectors.mapping(
                                transaction -> transaction.getAmount().abs(),
                                Collectors.reducing(BigDecimal.ZERO, BigDecimal::add))));
    }

    private static boolean isExpense(Transaction transaction) {
        return transaction.getAmount().signum() < 0;
    }

    private static boolean isExpenseIn(Transaction transaction, YearMonth month) {
        return isExpense(transaction) && YearMonth.from(transaction.getDate()).equals(month);
    }

    private static YearMonth parseMonth(String value) {
        try {
            return YearMonth.parse(value, MONTH_FORMAT);
        } catch (DateTimeParseException exception) {
            throw new IllegalArgumentException("Період має бути у форматі MM-yyyy", exception);
        }
    }
}
