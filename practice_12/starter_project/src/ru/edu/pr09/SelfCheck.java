package ru.edu.pr09;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Scanner;

/**
 * Тестовый раннер для Практической работы №12.
 * Содержит:
 * 1. 22 unit-проверки (18 базовых + 4 проверки Варианта 4);
 * 2. Data-driven режим чтения файла data/sample.csv с полным выводом записей БД;
 * 3. Интерактивный режим (--interactive) для защиты работы.
 *
 * Студент: Аниканов Никита
 * Группа: ЭФБО-12-25
 * Вариант: 4
 */
public class SelfCheck {

    public static void main(String[] args) {
        if (args.length > 0 && ("--interactive".equalsIgnoreCase(args[0]) || "-i".equalsIgnoreCase(args[0]))) {
            runInteractiveMode();
            return;
        }

        System.out.println("==================================================");
        System.out.println("   ПРАКТИЧЕСКАЯ РАБОТА №12. ТЕСТЫ SELFCHECK");
        System.out.println("   Вариант 4 (ЭФБО-12-25, Аниканов Никита)");
        System.out.println("==================================================\n");

        System.out.println("=== РЕЖИМ 1: Unit-проверки (18 базовых + Вариант 4) ===");
        // Демонстрация создания record Sale и автоматических accessor-методов (показатель 1)
        Sale demoSale = new Sale("S-01", "Иванов", "Москва", 50000);
        System.out.println("DEMO Sale record: id=" + demoSale.id()
                + ", manager=" + demoSale.manager()
                + ", region=" + demoSale.region()
                + ", amount=" + demoSale.amount());

        int pass = 0;
        int totalTests = 22;

        SalesAnalyticsService service = new SalesAnalyticsService();

        List<Sale> baseSales = new ArrayList<>();
        baseSales.add(new Sale("S1", "Ivanov", "Moscow", 150000));
        baseSales.add(new Sale("S2", "Petrova", "SPb", 92000));
        baseSales.add(new Sale("S3", "Ivanov", "Moscow", 240000));
        baseSales.add(new Sale("S4", "Lee", "Kazan", 45000));

        // 1. topSales: 4 продажи, порог Варианта 4 (200000), limit=3 -> 1 продажа (S3)
        try {
            List<Sale> res = service.topSales(baseSales, 3);
            if (res.size() == 1 && "S3".equals(res.get(0).id())) {
                System.out.println("PASS 01: topSales(baseSales, 3) с порогом 200000 -> [S3(240000)]");
                pass++;
            } else {
                System.out.println("FAIL 01: получено " + res);
            }
        } catch (Exception e) {
            System.out.println("FAIL 01: " + e.getMessage());
        }

        // 2. topSales: пустой список -> пустой List (не null)
        try {
            List<Sale> res = service.topSales(List.of(), 50000, 3);
            if (res != null && res.isEmpty()) {
                System.out.println("PASS 02: topSales(пустой список) -> пустой List (не null)");
                pass++;
            } else {
                System.out.println("FAIL 02: получено " + res);
            }
        } catch (Exception e) {
            System.out.println("FAIL 02: " + e.getMessage());
        }

        // 3. topSales: все продажи ниже порога -> пустой List
        try {
            List<Sale> res = service.topSales(baseSales, 500000, 3);
            if (res != null && res.isEmpty()) {
                System.out.println("PASS 03: topSales(min=500000) -> пустой List");
                pass++;
            } else {
                System.out.println("FAIL 03: получено " + res);
            }
        } catch (Exception e) {
            System.out.println("FAIL 03: " + e.getMessage());
        }

        // 4. topSales: limit=2 при 4 подходящих продажах -> размер 2
        try {
            List<Sale> res = service.topSales(baseSales, 0, 2);
            if (res.size() == 2 && "S3".equals(res.get(0).id()) && "S1".equals(res.get(1).id())) {
                System.out.println("PASS 04: topSales(min=0, limit=2) -> ровно 2 элемента");
                pass++;
            } else {
                System.out.println("FAIL 04: получено " + res);
            }
        } catch (Exception e) {
            System.out.println("FAIL 04: " + e.getMessage());
        }

        // 5. topSales: исходный список не изменился (R1)
        try {
            String firstBefore = baseSales.get(0).id();
            int sizeBefore = baseSales.size();
            service.topSales(baseSales, 0, 2);
            if (baseSales.size() == sizeBefore && firstBefore.equals(baseSales.get(0).id())) {
                System.out.println("PASS 05: topSales не изменяет исходный список sales (R1, размер=4)");
                pass++;
            } else {
                System.out.println("FAIL 05: исходный список был изменён");
            }
        } catch (Exception e) {
            System.out.println("FAIL 05: " + e.getMessage());
        }

        // 6. maxSale: 4 продажи -> Optional с S3 (240000)
        try {
            Optional<Sale> max = service.maxSale(baseSales);
            if (max.isPresent() && "S3".equals(max.get().id()) && Math.abs(max.get().amount() - 240000.0) < 0.001) {
                System.out.println("PASS 06: maxSale(4 продажи) -> Optional[S3, 240000.0]");
                pass++;
            } else {
                System.out.println("FAIL 06: получено " + max);
            }
        } catch (Exception e) {
            System.out.println("FAIL 06: " + e.getMessage());
        }

        // 7. maxSale: пустой список -> Optional.empty (R2)
        try {
            Optional<Sale> max = service.maxSale(List.of());
            if (max.isEmpty()) {
                System.out.println("PASS 07: maxSale(пустой список) -> Optional.empty (R2)");
                pass++;
            } else {
                System.out.println("FAIL 07: ожидался Optional.empty, получено " + max);
            }
        } catch (Exception e) {
            System.out.println("FAIL 07: " + e.getMessage());
        }

        // 8. maxSale: одна продажа -> Optional с этой продажей
        try {
            Sale single = new Sale("S99", "Kuznetsov", "Omsk", 80000);
            Optional<Sale> max = service.maxSale(List.of(single));
            if (max.isPresent() && single.equals(max.get())) {
                System.out.println("PASS 08: maxSale(одна продажа) -> Optional[S99]");
                pass++;
            } else {
                System.out.println("FAIL 08: получено " + max);
            }
        } catch (Exception e) {
            System.out.println("FAIL 08: " + e.getMessage());
        }

        // 9. totalsByManager: 4 продажи, 3 менеджера -> Map размер 3, Ivanov=390000
        try {
            Map<String, Double> totals = service.totalsByManager(baseSales);
            if (totals.size() == 3
                    && Math.abs(totals.get("Ivanov") - 390000.0) < 0.001
                    && Math.abs(totals.get("Petrova") - 92000.0) < 0.001
                    && Math.abs(totals.get("Lee") - 45000.0) < 0.001) {
                System.out.println("PASS 09: totalsByManager -> Map(3): Ivanov=390000, Petrova=92000, Lee=45000");
                pass++;
            } else {
                System.out.println("FAIL 09: получено " + totals);
            }
        } catch (Exception e) {
            System.out.println("FAIL 09: " + e.getMessage());
        }

        // 10. totalsByManager: пустой список -> пустой Map (не null)
        try {
            Map<String, Double> totals = service.totalsByManager(List.of());
            if (totals != null && totals.isEmpty()) {
                System.out.println("PASS 10: totalsByManager(пустой список) -> пустой Map (не null)");
                pass++;
            } else {
                System.out.println("FAIL 10: получено " + totals);
            }
        } catch (Exception e) {
            System.out.println("FAIL 10: " + e.getMessage());
        }

        // 11. totalsByManager: все продажи одного менеджера -> Map размер 1
        try {
            List<Sale> oneManager = List.of(
                    new Sale("A1", "Ivanov", "Moscow", 100000),
                    new Sale("A2", "Ivanov", "SPb", 50000)
            );
            Map<String, Double> totals = service.totalsByManager(oneManager);
            if (totals.size() == 1 && Math.abs(totals.get("Ivanov") - 150000.0) < 0.001) {
                System.out.println("PASS 11: totalsByManager(один менеджер) -> Map(1): Ivanov=150000");
                pass++;
            } else {
                System.out.println("FAIL 11: получено " + totals);
            }
        } catch (Exception e) {
            System.out.println("FAIL 11: " + e.getMessage());
        }

        // 12. averageByRegion: регион Moscow, 2 продажи -> 195000.0
        try {
            double avg = service.averageByRegion(baseSales, "Moscow");
            if (Math.abs(avg - 195000.0) < 0.001) {
                System.out.println("PASS 12: averageByRegion(\"Moscow\") -> 195000.0");
                pass++;
            } else {
                System.out.println("FAIL 12: получено " + avg);
            }
        } catch (Exception e) {
            System.out.println("FAIL 12: " + e.getMessage());
        }

        // 13. averageByRegion: несуществующий регион -> 0.0 (orElse)
        try {
            double avg = service.averageByRegion(baseSales, "Ufa");
            if (Math.abs(avg - 0.0) < 0.001) {
                System.out.println("PASS 13: averageByRegion(\"Ufa\") -> 0.0 (orElse)");
                pass++;
            } else {
                System.out.println("FAIL 13: получено " + avg);
            }
        } catch (Exception e) {
            System.out.println("FAIL 13: " + e.getMessage());
        }

        // 14. averageByRegion: пустой список -> 0.0 (orElse)
        try {
            double avg = service.averageByRegion(List.of(), "Moscow");
            if (Math.abs(avg - 0.0) < 0.001) {
                System.out.println("PASS 14: averageByRegion(пустой список) -> 0.0");
                pass++;
            } else {
                System.out.println("FAIL 14: получено " + avg);
            }
        } catch (Exception e) {
            System.out.println("FAIL 14: " + e.getMessage());
        }

        // 15. Comparator: сортировка по amount по убыванию -> первая продажа максимальная
        try {
            List<Sale> res = service.topSales(baseSales, 0, 4);
            if (res.size() == 4
                    && res.get(0).amount() >= res.get(1).amount()
                    && res.get(1).amount() >= res.get(2).amount()
                    && res.get(2).amount() >= res.get(3).amount()) {
                System.out.println("PASS 15: Comparator (R3): сортировка по убыванию amount -> 240000, 150000, 92000, 45000");
                pass++;
            } else {
                System.out.println("FAIL 15: неверный порядок: " + res);
            }
        } catch (Exception e) {
            System.out.println("FAIL 15: " + e.getMessage());
        }

        // 16. Comparator: сортировка с thenComparing (при равенстве amount -> по manager)
        try {
            List<Sale> sameAmount = List.of(
                    new Sale("T1", "Petrova", "SPb", 220000),
                    new Sale("T2", "Ivanov", "Moscow", 220000),
                    new Sale("T3", "Lee", "Kazan", 220000)
            );
            List<Sale> res = service.topSales(sameAmount, 200000, 3);
            if ("Ivanov".equals(res.get(0).manager())
                    && "Lee".equals(res.get(1).manager())
                    && "Petrova".equals(res.get(2).manager())) {
                System.out.println("PASS 16: Comparator.thenComparing: при равных суммах -> Ivanov, Lee, Petrova");
                pass++;
            } else {
                System.out.println("FAIL 16: неверный порядок при равных суммах: " + res);
            }
        } catch (Exception e) {
            System.out.println("FAIL 16: " + e.getMessage());
        }

        // 17. Побочные эффекты (R5): повторный вызов даёт одинаковый независимый результат
        try {
            List<Sale> r1 = service.topSales(baseSales, 50000, 3);
            List<Sale> r2 = service.topSales(baseSales, 50000, 3);
            if (r1 != r2 && r1.equals(r2) && baseSales.size() == 4) {
                System.out.println("PASS 17: Отсутствие побочных эффектов (R5): каждый вызов возвращает новый независимый List");
                pass++;
            } else {
                System.out.println("FAIL 17: нарушена независимость результатов");
            }
        } catch (Exception e) {
            System.out.println("FAIL 17: " + e.getMessage());
        }

        // 18. Stream конвейер filter -> sorted -> limit -> collect возвращает новый List
        try {
            List<Sale> res = service.topSales(baseSales, 50000, 3);
            if (res.size() == 3 && res != baseSales && "S2".equals(res.get(2).id())) {
                System.out.println("PASS 18: Stream конвейер filter->sorted->limit->collect: новый List из 3 продаж");
                pass++;
            } else {
                System.out.println("FAIL 18: получено " + res);
            }
        } catch (Exception e) {
            System.out.println("FAIL 18: " + e.getMessage());
        }

        // 19. Вариант 4 (Часть А): граница порога 200000 включается в topSales
        try {
            List<Sale> edge = List.of(
                    new Sale("E1", "Ivanov", "Moscow", 200000),
                    new Sale("E2", "Petrova", "SPb", 260000)
            );
            List<Sale> res = service.topSales(edge, 5);
            if (res.size() == 2 && "E1".equals(res.get(1).id())) {
                System.out.println("PASS 19: Вариант 4 (Часть А): продажа ровно 200000 попадает в topSales");
                pass++;
            } else {
                System.out.println("FAIL 19: продажа ровно 200000 не попала в выборку: " + res);
            }
        } catch (Exception e) {
            System.out.println("FAIL 19: " + e.getMessage());
        }

        // 20. Вариант 4 (Часть А): продажа 199999 (на рубль меньше 200000) не попадает в topSales
        try {
            List<Sale> edge = List.of(
                    new Sale("E1", "Ivanov", "Moscow", 199999),
                    new Sale("E2", "Petrova", "SPb", 200000)
            );
            List<Sale> res = service.topSales(edge, 5);
            if (res.size() == 1 && "E2".equals(res.get(0).id())) {
                System.out.println("PASS 20: Вариант 4 (Часть А): продажа 199999 исключена при пороге 200000");
                pass++;
            } else {
                System.out.println("FAIL 20: продажа 199999 попала в выборку: " + res);
            }
        } catch (Exception e) {
            System.out.println("FAIL 20: " + e.getMessage());
        }

        // 21. Вариант 4 (Часть Б): bestManager возвращает менеджера с максимальной суммарной выручкой
        try {
            Optional<String> best = service.bestManager(baseSales);
            if (best.isPresent() && "Ivanov".equals(best.get()) && baseSales.size() == 4) {
                System.out.println("PASS 21: Вариант 4 (Часть Б): bestManager(baseSales) -> Optional[Ivanov] (390000)");
                pass++;
            } else {
                System.out.println("FAIL 21: ожидался Ivanov, получено " + best);
            }
        } catch (Exception e) {
            System.out.println("FAIL 21: " + e.getMessage());
        }

        // 22. Вариант 4 (Часть Б): bestManager на пустом/null списке -> Optional.empty (R2)
        try {
            Optional<String> emptyRes = service.bestManager(List.of());
            Optional<String> nullRes = service.bestManager(null);
            if (emptyRes.isEmpty() && nullRes.isEmpty()) {
                System.out.println("PASS 22: Вариант 4 (Часть Б): bestManager(пустой/null список) -> Optional.empty (R2)");
                pass++;
            } else {
                System.out.println("FAIL 22: emptyRes=" + emptyRes + ", nullRes=" + nullRes);
            }
        } catch (Exception e) {
            System.out.println("FAIL 22: " + e.getMessage());
        }

        System.out.println("--------------------------------------------------");
        System.out.printf("Итог Unit-тестов: %d / %d PASS%n", pass, totalTests);
        System.out.println("--------------------------------------------------\n");

        runDataDrivenTests(service);
    }

    private static void runDataDrivenTests(SalesAnalyticsService service) {
        System.out.println("=== РЕЖИМ 2: Data-Driven тестирование (data/sample.csv) ===");
        String[] candidatePaths = {
            "data/sample.csv",
            "starter_project/data/sample.csv",
            "practice_12/starter_project/data/sample.csv",
            "practice_12/data/sample.csv",
            "../data/sample.csv"
        };

        Path file = null;
        for (int i = 0; i < candidatePaths.length; i++) {
            Path p = Path.of(candidatePaths[i]);
            if (Files.exists(p)) {
                file = p;
                break;
            }
        }

        if (file == null) {
            System.out.println("FAIL: Файл data/sample.csv не найден.");
            return;
        }

        List<Sale> loadedSales = new ArrayList<>();
        int passed = 0;
        int total = 0;

        try (BufferedReader br = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String line;
            boolean firstLine = true;
            while ((line = br.readLine()) != null) {
                if (firstLine) {
                    firstLine = false;
                    continue;
                }
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                    continue;
                }

                String[] parts = trimmed.split(";", -1);
                if (parts.length < 5) {
                    System.out.println("FAIL: некорректная строка CSV: " + trimmed);
                    continue;
                }

                String id = parts[0];
                String manager = parts[1];
                String region = parts[2];
                double amount = Double.parseDouble(parts[3]);
                String expected = parts[4];

                Sale sale = new Sale(id, manager, region, amount);
                loadedSales.add(sale);
                total++;

                boolean isLarge = !service.topSales(List.of(sale), 1).isEmpty();
                String actual = isLarge ? "LARGE" : "REGULAR";

                if (expected.equals(actual)) {
                    System.out.printf("PASS data/%02d: %s (%s, %s, %.0f) -> %s (ожидалось: %s)%n",
                            total, id, manager, region, amount, actual, expected);
                    passed++;
                } else {
                    System.out.printf("FAIL data/%02d: %s -> %s (ожидалось: %s)%n",
                            total, id, actual, expected);
                }
            }
        } catch (IOException e) {
            System.out.println("Ошибка чтения sample.csv: " + e.getMessage());
            return;
        }

        Optional<Sale> maxSale = service.maxSale(loadedSales);
        Map<String, Double> totals = service.totalsByManager(loadedSales);
        Optional<String> bestManager = service.bestManager(loadedSales);
        double avgMoscow = service.averageByRegion(loadedSales, "Moscow");

        System.out.println("--------------------------------------------------");
        System.out.printf("Все записи базы sample.csv (%d продаж):%n", loadedSales.size());
        loadedSales.stream().forEach(s -> System.out.println("  " + s));
        System.out.println("--------------------------------------------------");
        System.out.printf("Агрегаты по sample.csv (%d продаж):%n", loadedSales.size());
        System.out.printf("  topSales (>= 200000): %s%n", service.topSales(loadedSales, loadedSales.size()));
        System.out.printf("  bestManager: %s%n", bestManager.orElse("нет"));
        System.out.printf("  maxSale: %s%n", maxSale.map(s -> s.id() + " (" + s.amount() + ")").orElse("нет"));
        System.out.printf("  totalsByManager: %s%n", totals);
        System.out.printf("  averageByRegion(Moscow): %.2f%n", avgMoscow);
        System.out.println("--------------------------------------------------");
        System.out.printf("Итог Data-Driven: %d / %d PASS%n", passed, total);
        System.out.println("--------------------------------------------------\n");
    }

    private static void runInteractiveMode() {
        SalesAnalyticsService service = new SalesAnalyticsService();
        List<Sale> sales = new ArrayList<>();
        Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8);

        System.out.println("==================================================");
        System.out.println("   ИНТЕРАКТИВНЫЙ РЕЖИМ АНАЛИТИКИ ПРОДАЖ (ПР12)");
        System.out.println("   Вариант 4 (ЭФБО-12-25, Аниканов Никита)");
        System.out.println("   Формат ввода: <id> <manager> <region> <amount>");
        System.out.println("   Пример: S1 Ivanov Moscow 250000");
        System.out.println("   Для показа отчёта введите 'report', для выхода — 'exit'");
        System.out.println("==================================================");

        while (true) {
            System.out.print("\nВведите продажу (или report / exit) > ");
            if (!scanner.hasNextLine()) {
                break;
            }
            String line = scanner.nextLine().trim();
            if (line.isEmpty() || "exit".equalsIgnoreCase(line) || "quit".equalsIgnoreCase(line)) {
                System.out.println("Завершение интерактивного режима.");
                break;
            }

            if ("report".equalsIgnoreCase(line)) {
                System.out.println("=> Всего продаж: " + sales.size());
                System.out.println("=> Топ-3 очень крупных (>= 200000): " + service.topSales(sales, 3));
                System.out.println("=> Лучший менеджер (bestManager): " + service.bestManager(sales).orElse("нет"));
                System.out.println("=> Максимум: " + service.maxSale(sales).map(Sale::toString).orElse("нет"));
                System.out.println("=> Суммы по менеджерам: " + service.totalsByManager(sales));
                continue;
            }

            String[] parts = line.contains(";") ? line.split(";") : line.split("\\s+");
            if (parts.length < 4) {
                System.out.println("Ошибка: нужно 4 поля (<id> <manager> <region> <amount>)");
                continue;
            }

            try {
                String id = parts[0].trim();
                String manager = parts[1].trim();
                String region = parts[2].trim();
                double amount = Double.parseDouble(parts[3].trim());

                Sale sale = new Sale(id, manager, region, amount);
                sales.add(sale);
                System.out.println("=> Добавлено: " + sale);
                System.out.println("=> Лучший менеджер: "
                        + service.bestManager(sales).orElse("нет")
                        + ", средняя по региону " + region + ": "
                        + String.format("%.2f", service.averageByRegion(sales, region)));
            } catch (Exception e) {
                System.out.println("=> Ошибка ввода: " + e.getMessage());
            }
        }
    }
}
