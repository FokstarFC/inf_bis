package ru.edu.pr04;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.Scanner;

/**
 * Тестовый раннер для Практической работы №7 (Вариант 4).
 * Содержит:
 * 1. 22 Unit-проверки (18 базовых инвариантов + 4 проверки Варианта 4).
 * 2. Data-Driven тестирование (чтение data/sample.csv).
 * 3. Интерактивный консольный режим демонстрации.
 */
public class SelfCheck {

    public static void main(String[] args) {
        System.out.println("РЕЖИМ 1: Unit-проверки (Вариант 4)");
        int pass = 0;
        int totalTests = 22;

        Employee emp = new Employee("E01", "Иван Иванов");
        Product p1 = new Product("P1", "Mouse", 1000.0);
        Product p2 = new Product("P2", "Keyboard", 2000.0);
        // Product p1 = new Product("M01","Monitor",32990);
        // Product p2 = new Product("X","Y",0);


        // 1. Проверка корректности цены товара
        try { if (p1.getPrice() == 1000.0) pass++; } catch (Exception e) {}

        // 2. Инвариант: цена товара должна быть > 0 (отклонение price = 0)
        try { new Product("M01", "Monitor", 0); } catch (IllegalArgumentException e) { pass++; }

        // 3. Инвариант: артикул товара не должен быть null
        try { new Product(null, "Cable", 12000); } catch (IllegalArgumentException e) { pass++; }

        // 4. Позиция заказа: корректное количество
        try { if (new OrderItem(p1, 5).getQuantity() == 5) pass++; } catch (Exception e) {}

        // 5. Позиция заказа: запрет превышения лимита количества (100)
        try {
            OrderItem item = new OrderItem(p1, 5);
            item.increase(96);
        } catch (IllegalArgumentException e) { pass++; }

        // 6. Расчет стоимости позиции (3 * 1000 = 3000)
        try { if (new OrderItem(p1, 3).getLineTotal() == 3000.0) pass++; } catch (Exception e) {}

        // 7. Добавление товара в заказ (размер списка позиций = 1)
        try {
            Order o = new Order(emp);
            o.addProduct(p1, 2);
            if (o.getItems().size() == 1) pass++;
        } catch (Exception e) {}

        // 8. Вариант 4 (Часть А): Запрет добавления дубликата товара (выброс IllegalStateException)
        try {
            Order o = new Order(emp);
            o.addProduct(p1, 2);
            o.addProduct(p1, 3);
        } catch (IllegalStateException e) { pass++; }

        // 9. Запрет добавления товара в подтверждённый заказ (CONFIRMED)
        try {
            Order o = new Order(emp);
            o.addProduct(p1, 1);
            o.confirm();
            o.addProduct(p2, 1);
        } catch (IllegalStateException e) { pass++; }

        // 10. Запрет превышения максимального количества при создании позиции (> 100)
        try {
            Order o = new Order(emp);
            o.addProduct(p1, 101);
        } catch (IllegalArgumentException e) { pass++; }

        // 11. Удаление позиции товара из заказа
        try {
            Order o = new Order(emp);
            o.addProduct(p1, 2);
            o.removeProduct("P1");
            if (o.getItems().isEmpty()) pass++;
        } catch (Exception e) {}

        // 12. Удаление несуществующей позиции не ломает заказ
        try {
            Order o = new Order(emp);
            o.addProduct(p1, 2);
            o.removeProduct("P99");
            if (o.getItems().size() == 1) pass++;
        } catch (Exception e) {}

        // 13. Итоговая стоимость пустого заказа равна 0.0
        try { if (new Order(emp).total() == 0.0) pass++; } catch (Exception e) {}

        // 14. Расчет общей стоимости заказа с несколькими позициями
        try {
            Order o = new Order(emp);
            o.addProduct(p1, 2);
            o.addProduct(p2, 3);
            if (o.total() == 8000.0) pass++;
        } catch (Exception e) {}

        // 15. Подтверждение заказа: статус становится CONFIRMED
        try {
            Order o = new Order(emp);
            o.addProduct(p1, 1);
            o.confirm();
            if (o.getStatus() == OrderStatus.CONFIRMED) pass++;
        } catch (Exception e) {}

        // 16. Запрет повторного подтверждения заказа
        try {
            Order o = new Order(emp);
            o.addProduct(p1, 1);
            o.confirm();
            o.confirm();
        } catch (IllegalStateException e) { pass++; }

        // 17. Инкапсуляция: защита внутренней коллекции от прямого добавления извне
        try {
            Order o = new Order(emp);
            o.addProduct(p1, 1);
            o.getItems().add(new OrderItem(p2, 1));
        } catch (UnsupportedOperationException e) { pass++; }

        // 18. Запрет подтверждения пустого заказа
        try { new Order(emp).confirm(); } catch (IllegalStateException e) { pass++; }

        // 19. Вариант 4 (Часть А): Разрешение удаления товара ПОСЛЕ подтверждения заказа
        try {
            Order o = new Order(emp);
            o.addProduct(p1, 1);
            o.confirm();
            o.removeProduct("P1");
            if (o.getItems().isEmpty()) pass++;
        } catch (Exception e) {}

        // 20. Вариант 4 (Часть А): Запрет дубликатов даже при создании нового объекта Product с тем же id
        try {
            Order o = new Order(emp);
            o.addProduct(p1, 1);
            o.addProduct(new Product("P1", "Mouse Copy", 1000.0), 1);
        } catch (IllegalStateException e) { pass++; }

        // 21. Вариант 4 (Часть Б): Проверка метода addPositionCount() для заказа из 2 позиций
        try {
            Order o = new Order(emp);
            o.addProduct(p1, 2);
            o.addProduct(p2, 5);
            if (o.addPositionCount() == 2) pass++;
        } catch (Exception e) {}

        // 22. Вариант 4 (Часть Б): Проверка метода addPositionCount() для пустого заказа
        try {
            if (new Order(emp).addPositionCount() == 0) pass++;
        } catch (Exception e) {}

        System.out.println("Unit-tests passed: " + pass + "/" + totalTests);

        System.out.println("\nРЕЖИМ 2: Data-Driven тестирование (sample.csv)");
        runDataDrivenTests(emp);

        if (args.length > 0 && "--interactive".equals(args[0])) {
            System.out.println("\n=== РЕЖИМ 3: Интерактивный режим ===");
            runInteractiveMode(emp);
        }
    }

    /**
     * Режим Data-Driven тестирования: последовательное чтение строк файла sample.csv.
     */
    private static void runDataDrivenTests(Employee emp) {
        try {
            List<String> lines = Files.readAllLines(Paths.get("data/sample.csv"));
            Order order = new OrderService().createOrder(emp);
            int passed = 0, total = 0;

            for (int i = 0; i < lines.size(); i++) {
                String line = lines.get(i).trim();
                if (line.isEmpty() || line.startsWith("#") || i == 0) continue;

                String[] parts = line.split(";", -1);
                if (parts.length < 5) continue;

                total++;
                String id = parts[0].trim();
                String name = parts[1].trim();
                double price = Double.parseDouble(parts[2].trim());
                int qty = Integer.parseInt(parts[3].trim());
                String expected = parts[4].trim();

                try {
                    Product p = new Product(id, name, price);
                    order.addProduct(p, qty);
                    if (expected.startsWith("OK")) {
                        System.out.printf("PASS data/%d: %s -> Добавлено%n", total, id);
                        passed++;
                    } else {
                        System.out.printf("FAIL data/%d: Ожидалась ошибка %s%n", total, expected);
                    }
                } catch (Exception e) {
                    if (expected.startsWith("SKIP") || expected.startsWith("REJECT")) {
                        System.out.printf("PASS data/%d: Корректно отклонено: %s%n", total, e.getMessage());
                        passed++;
                    } else {
                        System.out.printf("FAIL data/%d: Неожиданная ошибка %s%n", total, e.getMessage());
                    }
                }
            }
            System.out.println("Data-driven: " + passed + "/" + total + " passed. Итого позиций: " + order.addPositionCount() + ", сумма: " + order.total());
        } catch (Exception e) {
            System.out.println("Ошибка при чтении sample.csv: " + e.getMessage());
        }
    }

    /**
     * Консольный интерактивный режим для демонстрации работы приложения.
     */
    private static void runInteractiveMode(Employee emp) {
        Scanner scanner = new Scanner(System.in);
        Order order = new OrderService().createOrder(emp);
        System.out.println("Команды: add <id> <name> <price> <qty>, remove <id>, total, items, confirm, status, exit");
        System.out.print("> ");

        while (scanner.hasNextLine()) {
            String line = scanner.nextLine().trim();
            if ("exit".equalsIgnoreCase(line) || line.isEmpty()) break;

            String[] parts = line.split("\\s+");
            String cmd = parts[0].toLowerCase();

            try {
                switch (cmd) {
                    case "add" -> {
                        Product p = new Product(parts[1], parts[2], Double.parseDouble(parts[3]));
                        order.addProduct(p, Integer.parseInt(parts[4]));
                        System.out.println("Товар добавлен.");
                    }
                    case "remove" -> {
                        order.removeProduct(parts[1]);
                        System.out.println("Позиция удалена.");
                    }
                    case "total" -> System.out.println("Итого: " + order.total());
                    case "items" -> {
                        System.out.println("Уникальных позиций (В4): " + order.addPositionCount());
                        for (OrderItem item : order.getItems()) {
                            System.out.println(" - " + item.getProduct().getId() + " x " + item.getQuantity() + " = " + item.getLineTotal());
                        }
                    }
                    case "confirm" -> {
                        order.confirm();
                        System.out.println("Заказ подтверждён!");
                    }
                    case "status" -> System.out.println("Статус: " + order.getStatus());
                    default -> System.out.println("Неизвестная команда!");
                }
            } catch (Exception e) {
                System.out.println("Ошибка: " + e.getMessage());
            }
            System.out.print("> ");
        }
    }
}
