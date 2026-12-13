package ua.duikt.orders.sync;

import ua.duikt.orders.exception.OrderProcessingException;
import ua.duikt.orders.model.Order;
import ua.duikt.orders.model.Product;
import ua.duikt.orders.processing.OrderProcessor;
import ua.duikt.orders.storage.OrderRepository;

import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public final class OrderSyncService implements AutoCloseable {
    private final OrderRepository repository;
    private final ExecutorService executor;
    private final ConcurrentLinkedQueue<CompletableFuture<?>> submittedTasks =
            new ConcurrentLinkedQueue<>();
    private volatile boolean closed;

    public OrderSyncService(OrderRepository repository, int threadCount) {
        this.repository = Objects.requireNonNull(repository, "repository");
        if (threadCount < 1) {
            throw new IllegalArgumentException("Кількість потоків має бути додатною");
        }
        this.executor = Executors.newFixedThreadPool(threadCount);
    }

    public <T extends Product> CompletableFuture<Order<T>> submit(Order<T> order) {
        if (closed) {
            throw new IllegalStateException("Сервіс уже закрито");
        }

        OrderProcessor<T> processor = new OrderProcessor<>(this::logProcessing);
        CompletableFuture<Order<T>> task = CompletableFuture.supplyAsync(() -> {
            try {
                Order<T> completedOrder = processor.process(order);
                repository.save(completedOrder);
                return completedOrder;
            } catch (OrderProcessingException exception) {
                throw new CompletionException(exception);
            }
        }, executor);
        submittedTasks.add(task);
        return task;
    }

    public void awaitAll() {
        CompletableFuture<?>[] tasks = submittedTasks.toArray(CompletableFuture[]::new);
        CompletableFuture.allOf(tasks).join();
    }

    private void logProcessing(Order<? extends Product> order) {
        System.out.printf("[%s] Обробляється замовлення %s, товарів: %d%n",
                Thread.currentThread().getName(),
                order.getId(),
                order.getProducts().size());
    }

    @Override
    public void close() {
        closed = true;
        executor.shutdown();
        try {
            if (!executor.awaitTermination(10, TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }
        } catch (InterruptedException exception) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}
