package ua.duikt.finance;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

/** Keeps console presentation separate from transaction analysis. */
public abstract class TransactionReportGenerator {
    private static final BigDecimal STAR_UNIT = new BigDecimal("1000");
    private static final DateTimeFormatter MONTH_FORMAT = DateTimeFormatter.ofPattern("MM-yyyy");

    private TransactionReportGenerator() {
    }

    public static void printBalanceReport(BigDecimal balance) {
        System.out.println("Загальний баланс: " + money(balance) + " грн");
    }

    public static void printTransactionsCountByMonth(String month, int count) {
        System.out.println("Кількість транзакцій за " + month + ": " + count);
    }

    public static void printTopExpensesReport(List<Transaction> transactions) {
        System.out.println("10 найбільших витрат:");
        if (transactions.isEmpty()) {
            System.out.println("  Витрат не знайдено.");
            return;
        }
        transactions.forEach(transaction -> System.out.println("  " + transaction.getDate()
                + " | " + transaction.getCategory()
                + " | " + transaction.getDescription()
                + " | " + money(transaction.getAmount().abs()) + " грн"));
    }

    public static void printLargestAndSmallest(String period,
                                               Transaction largest,
                                               Transaction smallest) {
        System.out.println("Екстремальні витрати за " + period + ":");
        System.out.println("  Найбільша: " + (largest == null
                ? "немає витрат"
                : largest.getDescription() + " — " + money(largest.getAmount().abs()) + " грн"));
        System.out.println("  Найменша: " + (smallest == null
                ? "немає витрат"
                : smallest.getDescription() + " — " + money(smallest.getAmount().abs()) + " грн"));
    }

    public static void printExpenseBreakdown(Map<String, BigDecimal> categories,
                                             Map<YearMonth, BigDecimal> months) {
        System.out.println("Витрати за категоріями (* ≈ 1 000 грн):");
        categories.forEach(TransactionReportGenerator::printBar);
        System.out.println("Витрати за місяцями (* ≈ 1 000 грн):");
        months.forEach((month, amount) -> printBar(month.format(MONTH_FORMAT), amount));
    }

    private static void printBar(String label, BigDecimal amount) {
        long stars = amount.divide(STAR_UNIT, 0, RoundingMode.FLOOR).longValue();
        System.out.printf("  %-18s %10s грн  %s%n",
                label, money(amount), "*".repeat((int) Math.min(stars, 60)));
    }

    private static String money(BigDecimal amount) {
        return amount.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }
}
