# Практична робота №4 — багатопотокова система замовлень

Java 17+ / Maven 3.8+. Проєкт складається з трьох JPMS-модулів:

| Модуль | Призначення |
| --- | --- |
| ua.duikt.orders.processing | Модель товарів і замовлень, обмежений узагальнений обробник |
| ua.duikt.orders.storage | Потокобезпечне зберігання замовлень у ConcurrentHashMap |
| ua.duikt.orders.sync | Пул потоків, асинхронне надсилання замовлень і демонстраційний запуск |

Модель містить Product, Electronics, Clothing та Order<T extends Product>. Класи Electronics і Clothing мають Lombok-анотацію @Builder. Демо створює приклади товарів через JavaFaker.

OrderProcessor<T extends Product> перевіряє замовлення та переводить його зі стану RECEIVED через PROCESSING до PROCESSED. Некоректне порожнє замовлення породжує перевірюваний OrderProcessingException; виняток зберігається як причина CompletionException у асинхронному завданні. Виняток не є узагальненим, оскільки Java забороняє узагальнені підкласи Throwable.

Пакети експортуються лише там, де вони потрібні споживачам. Внутрішні поля, executor та мапа сховища залишаються приватними. Кожен module-info.java декларує потрібні requires та exports.

У OrderManagementApp лямбда-вирази створюють асинхронні задачі й фільтрують результати. Посилання sync::submit передається до forEach, щоб поставити різні типи замовлень у чергу.

## Запуск модульного демо у Windows PowerShell

З кореня проєкту виконайте:

    mvn clean install
    mvn -pl order-sync dependency:copy-dependencies -DincludeScope=runtime -DoutputDirectory=target/modules
    java --module-path "order-sync/target/classes;order-sync/target/modules/*" --module ua.duikt.orders.sync/ua.duikt.orders.sync.OrderManagementApp

javafaker використовується як автоматичний модуль javafaker. Усі runtime-залежності копіюються до order-sync/target/modules.

PDF у docs містить приклади-підказки. Повний перелік вимог узято з формулювання завдання.
