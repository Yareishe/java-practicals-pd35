package ua.duikt.orders.sync;

import com.github.javafaker.Faker;
import ua.duikt.orders.model.Clothing;
import ua.duikt.orders.model.Electronics;
import ua.duikt.orders.model.Order;
import ua.duikt.orders.model.Product;
import ua.duikt.orders.storage.InMemoryOrderRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ThreadLocalRandom;

public final class OrderManagementApp {
    private OrderManagementApp() {
    }

    public static void main(String[] args) {
        Faker faker = new Faker();
        InMemoryOrderRepository repository = new InMemoryOrderRepository();
        List<Electronics> electronics = List.of(
                createElectronics(faker),
                createElectronics(faker),
                createElectronics(faker));
        List<Clothing> clothing = List.of(
                createClothing(faker),
                createClothing(faker),
                createClothing(faker));

        List<Order<Electronics>> electronicsOrders =
                electronics.stream().map(Order::of).toList();
        List<Order<Clothing>> clothingOrders =
                clothing.stream().map(Order::of).toList();

        try (OrderSyncService sync = new OrderSyncService(repository, 4)) {
            electronicsOrders.forEach(sync::submit);
            clothingOrders.forEach(sync::submit);
            sync.awaitAll();
        } catch (CompletionException exception) {
            System.err.println("Збій під час обробки замовлення: "
                    + exception.getCause().getMessage());
            return;
        }

        List<Order<? extends Product>> completedOrders = repository.findAll();
        completedOrders.forEach(System.out::println);

        long clothingOrdersCount = completedOrders.stream()
                .filter(order -> order.getProducts().stream()
                        .anyMatch(Clothing.class::isInstance))
                .count();
        System.out.printf("Усього збережено: %d; замовлень з одягом: %d%n",
                completedOrders.size(), clothingOrdersCount);
    }

    private static Electronics createElectronics(Faker faker) {
        return Electronics.builder()
                .id(java.util.UUID.randomUUID())
                .name(faker.commerce().productName())
                .price(BigDecimal.valueOf(faker.number().randomDouble(2, 2_000, 80_000)))
                .brand(faker.company().name())
                .warrantyMonths(ThreadLocalRandom.current().nextInt(6, 37))
                .build();
    }

    private static Clothing createClothing(Faker faker) {
        String[] sizes = {"XS", "S", "M", "L", "XL"};
        return Clothing.builder()
                .id(java.util.UUID.randomUUID())
                .name(faker.commerce().productName())
                .price(BigDecimal.valueOf(faker.number().randomDouble(2, 300, 8_000)))
                .size(sizes[ThreadLocalRandom.current().nextInt(sizes.length)])
                .material(faker.lorem().word())
                .build();
    }
}
