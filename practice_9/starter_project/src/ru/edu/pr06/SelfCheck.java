package ru.edu.pr06;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * Тестовый раннер и демонстрационный модуль для Практической работы №9 (Вариант 4).
 * Включает в себя:
 * 1. 26 комплексных unit-проверок (18 базовых проверок R1–R9 + проверки Варианта 4);
 * 2. Data-driven режим тестирования на основе файла data/sample.csv;
 * 3. Интерактивную консоль для защиты работы перед преподавателем.
 */
public class SelfCheck {

    public static void main(String[] args) {
        if (args.length > 0 && ("--interactive".equalsIgnoreCase(args[0]) || "-i".equalsIgnoreCase(args[0]))) {
            runInteractiveMode();
            return;
        }

        System.out.println("==================================================");
        System.out.println("   ПРАКТИЧЕСКАЯ РАБОТА №9. ТЕСТЫ SELFCHECK");
        System.out.println("   Вариант 1 (ЭФБО-12-25, Аниканов Никита)");
        System.out.println("==================================================\n");

        System.out.println("=== РЕЖИМ 1: Unit-проверки (18 базовых + Вариант 1) ===");
        int pass = 0;
        int totalTests = 26;

        // --- 1. StockItem: корректное создание ---
        try {
            StockItem item = new StockItem("NB-01", "Notebook", Category.COMPUTER, 12);
            if ("NB-01".equals(item.getCode()) &&
                "Notebook".equals(item.getName()) &&
                item.getCategory() == Category.COMPUTER &&
                item.getQuantity() == 12) {
                System.out.println("PASS 01: StockItem конструктор: корректное создание (qty=12)");
                pass++;
            } else {
                System.out.println("FAIL 01: Поля StockItem не совпадают с переданными значениями");
            }
        } catch (Exception e) {
            System.out.println("FAIL 01: Неожиданное исключение: " + e.getMessage());
        }

        // --- 2. StockItem: quantity < 0 (R7) ---
        try {
            new StockItem("XX-01", "Broken", Category.COMPUTER, -1);
            System.out.println("FAIL 02: Ожидался IllegalArgumentException при quantity < 0");
        } catch (IllegalArgumentException e) {
            System.out.println("PASS 02: StockItem: quantity < 0 -> IAE (" + e.getMessage() + ")");
            pass++;
        } catch (Exception e) {
            System.out.println("FAIL 02: Неверный тип исключения: " + e);
        }

        // --- 3. StockItem: пустой или null код (R8) ---
        try {
            new StockItem("   ", "Notebook", Category.COMPUTER, 10);
            System.out.println("FAIL 03: Ожидался IllegalArgumentException при пустом коде");
        } catch (IllegalArgumentException e) {
            System.out.println("PASS 03: StockItem: blank code -> IAE (" + e.getMessage() + ")");
            pass++;
        } catch (Exception e) {
            System.out.println("FAIL 03: Неверный тип исключения: " + e);
        }

        // --- 4. StockItem: пустое или null наименование (R8) ---
        try {
            new StockItem("NB-02", null, Category.COMPUTER, 10);
            System.out.println("FAIL 04: Ожидался IllegalArgumentException при name = null");
        } catch (IllegalArgumentException e) {
            System.out.println("PASS 04: StockItem: null name -> IAE (" + e.getMessage() + ")");
            pass++;
        } catch (Exception e) {
            System.out.println("FAIL 04: Неверный тип исключения: " + e);
        }

        // --- 5. StockItem: категория = null (R4) ---
        try {
            new StockItem("NB-03", "Notebook", null, 10);
            System.out.println("FAIL 05: Ожидался IllegalArgumentException при category = null");
        } catch (IllegalArgumentException e) {
            System.out.println("PASS 05: StockItem: null category -> IAE (" + e.getMessage() + ")");
            pass++;
        } catch (Exception e) {
            System.out.println("FAIL 05: Неверный тип исключения: " + e);
        }

        // --- 6. StockItem.increase: корректное увеличение (TODO 1) ---
        try {
            StockItem item = new StockItem("NB-01", "Notebook", Category.COMPUTER, 12);
            item.increase(5);
            if (item.getQuantity() == 17) {
                System.out.println("PASS 06: StockItem.increase: 12 + 5 -> 17");
                pass++;
            } else {
                System.out.println("FAIL 06: Неверный остаток: " + item.getQuantity());
            }
        } catch (Exception e) {
            System.out.println("FAIL 06: Неожиданное исключение: " + e.getMessage());
        }

        // --- 7. StockItem.increase: q <= 0 ---
        try {
            StockItem item = new StockItem("NB-01", "Notebook", Category.COMPUTER, 12);
            item.increase(0);
            System.out.println("FAIL 07: Ожидался IllegalArgumentException при increase(0)");
        } catch (IllegalArgumentException e) {
            System.out.println("PASS 07: StockItem.increase: q <= 0 -> IAE (" + e.getMessage() + ")");
            pass++;
        } catch (Exception e) {
            System.out.println("FAIL 07: Неверный тип исключения: " + e);
        }

        // --- 8. StockItem.decrease: корректное уменьшение с сохранением резерва >= 10 (TODO 2 / Вариант 4) ---
        try {
            StockItem item = new StockItem("NB-01", "Notebook", Category.COMPUTER, 25);
            item.decrease(5);
            if (item.getQuantity() == 20) {
                System.out.println("PASS 08: StockItem.decrease: 25 - 5 -> 20 (остаток >= 10)");
                pass++;
            } else {
                System.out.println("FAIL 08: Неверный остаток: " + item.getQuantity());
            }
        } catch (Exception e) {
            System.out.println("FAIL 08: Неожиданное исключение: " + e.getMessage());
        }

        // --- 9. StockItem.decrease: q <= 0 ---
        try {
            StockItem item = new StockItem("NB-01", "Notebook", Category.COMPUTER, 20);
            item.decrease(-2);
            System.out.println("FAIL 09: Ожидался IllegalArgumentException при decrease <= 0");
        } catch (IllegalArgumentException e) {
            System.out.println("PASS 09: StockItem.decrease: q <= 0 -> IAE (" + e.getMessage() + ")");
            pass++;
        } catch (Exception e) {
            System.out.println("FAIL 09: Неверный тип исключения: " + e);
        }

        // --- 10. StockItem.decrease: нарушение минимального резерва 5 единиц (R2 / Вариант 1) ---
        try {
            StockItem item = new StockItem("NB-01", "Notebook", Category.COMPUTER, 8);
            item.decrease(5); // 8 - 5 = 3 < 5!
            System.out.println("FAIL 10: Ожидался IllegalArgumentException при нарушении резерва 5 единиц");
        } catch (IllegalArgumentException e) {
            System.out.println("PASS 10: StockItem.decrease: остаток < 5 -> IAE (" + e.getMessage() + ")");
            pass++;
        } catch (Exception e) {
            System.out.println("FAIL 10: Неверный тип исключения: " + e);
        }

        // --- 11. StockItem.equals и hashCode: идентичность по code ---
        try {
            StockItem item1 = new StockItem("NB-01", "Notebook A", Category.COMPUTER, 12);
            StockItem item2 = new StockItem("NB-01", "Notebook B", Category.COMPUTER, 50);
            StockItem item3 = new StockItem("NB-99", "Notebook A", Category.COMPUTER, 12);

            if (item1.equals(item2) && item1.hashCode() == item2.hashCode() && !item1.equals(item3)) {
                System.out.println("PASS 11: StockItem: equals и hashCode согласованы по полю code");
                pass++;
            } else {
                System.out.println("FAIL 11: Нарушен контракт equals/hashCode");
            }
        } catch (Exception e) {
            System.out.println("FAIL 11: Неожиданное исключение: " + e.getMessage());
        }

        // --- 12. Warehouse.addItem: корректное добавление (TODO 3) ---
        try {
            Warehouse wh = new Warehouse();
            StockItem item = new StockItem("NB-01", "Notebook", Category.COMPUTER, 12);
            wh.addItem(item);
            if (wh.itemsCount() == 1 && wh.getItem("NB-01") != null) {
                System.out.println("PASS 12: Warehouse.addItem: позиция успешно добавлена в Map");
                pass++;
            } else {
                System.out.println("FAIL 12: Позиция не найдена в Map склада");
            }
        } catch (Exception e) {
            System.out.println("FAIL 12: Неожиданное исключение: " + e.getMessage());
        }

        // --- 13. Warehouse.addItem: дубликат кода (R1) ---
        try {
            Warehouse wh = new Warehouse();
            wh.addItem(new StockItem("NB-01", "Notebook 1", Category.COMPUTER, 12));
            wh.addItem(new StockItem("NB-01", "Notebook 2", Category.COMPUTER, 15));
            System.out.println("FAIL 13: Ожидался IllegalArgumentException при дублировании кода");
        } catch (IllegalArgumentException e) {
            System.out.println("PASS 13: Warehouse.addItem: дубликат кода -> IAE (" + e.getMessage() + ")");
            pass++;
        } catch (Exception e) {
            System.out.println("FAIL 13: Неверный тип исключения: " + e);
        }

        // --- 14. Warehouse.addItem: передача null (R8) ---
        try {
            Warehouse wh = new Warehouse();
            wh.addItem(null);
            System.out.println("FAIL 14: Ожидался IllegalArgumentException при addItem(null)");
        } catch (IllegalArgumentException e) {
            System.out.println("PASS 14: Warehouse.addItem: null item -> IAE (" + e.getMessage() + ")");
            pass++;
        } catch (Exception e) {
            System.out.println("FAIL 14: Неверный тип исключения: " + e);
        }

        // --- 15. Warehouse.receive: корректный приход (TODO 4) ---
        try {
            Warehouse wh = new Warehouse();
            wh.addItem(new StockItem("NB-01", "Notebook", Category.COMPUTER, 12));
            wh.receive("NB-01", 5);
            StockItem item = wh.getItem("NB-01");
            if (item.getQuantity() == 17 && wh.movementsCount() == 1) {
                System.out.println("PASS 15: Warehouse.receive: остаток 17, операция зафиксирована в журнале");
                pass++;
            } else {
                System.out.println("FAIL 15: Неверный остаток (" + item.getQuantity() + ") или счётчик движений (" + wh.movementsCount() + ")");
            }
        } catch (Exception e) {
            System.out.println("FAIL 15: Неожиданное исключение: " + e.getMessage());
        }

        // --- 16. Warehouse.receive: несуществующий код (R9) ---
        try {
            Warehouse wh = new Warehouse();
            wh.receive("UNKNOWN-99", 5);
            System.out.println("FAIL 16: Ожидался IllegalArgumentException при receive несуществующего кода");
        } catch (IllegalArgumentException e) {
            System.out.println("PASS 16: Warehouse.receive: неизвестный код -> IAE (" + e.getMessage() + ")");
            pass++;
        } catch (Exception e) {
            System.out.println("FAIL 16: Неверный тип исключения: " + e);
        }

        // --- 17. Warehouse.issue: корректная выдача с остатком >= 5 (TODO 5 / Вариант 1) ---
        try {
            Warehouse wh = new Warehouse();
            wh.addItem(new StockItem("NB-01", "Notebook", Category.COMPUTER, 20));
            wh.issue("NB-01", 5);
            StockItem item = wh.getItem("NB-01");
            if (item.getQuantity() == 15 && wh.movementsCount() == 1) {
                System.out.println("PASS 17: Warehouse.issue: остаток 15 (>= 5), движение добавлено");
                pass++;
            } else {
                System.out.println("FAIL 17: Неверный остаток (" + item.getQuantity() + ") или счётчик движений (" + wh.movementsCount() + ")");
            }
        } catch (Exception e) {
            System.out.println("FAIL 17: Неожиданное исключение: " + e.getMessage());
        }

        // --- 18. Warehouse.issue: выдача с нарушением резерва 5 единиц (R2 / Вариант 1) ---
        try {
            Warehouse wh = new Warehouse();
            wh.addItem(new StockItem("NB-01", "Notebook", Category.COMPUTER, 8));
            wh.issue("NB-01", 5); // 8 - 5 = 3 < 5!
            System.out.println("FAIL 18: Ожидался IllegalArgumentException при остатке < 5");
        } catch (IllegalArgumentException e) {
            System.out.println("PASS 18: Warehouse.issue: остаток < 5 -> IAE (" + e.getMessage() + ")");
            pass++;
        } catch (Exception e) {
            System.out.println("FAIL 18: Неверный тип исключения: " + e);
        }

        // --- 19. Warehouse.issue: несуществующий код (R9) ---
        try {
            Warehouse wh = new Warehouse();
            wh.issue("UNKNOWN-99", 2);
            System.out.println("FAIL 19: Ожидался IllegalArgumentException при issue несуществующего кода");
        } catch (IllegalArgumentException e) {
            System.out.println("PASS 19: Warehouse.issue: неизвестный код -> IAE (" + e.getMessage() + ")");
            pass++;
        } catch (Exception e) {
            System.out.println("FAIL 19: Неверный тип исключения: " + e);
        }

        // --- 20. Warehouse.findByCategory: фильтрация (TODO 6) ---
        try {
            Warehouse wh = new Warehouse();
            wh.addItem(new StockItem("NB-01", "Notebook 1", Category.COMPUTER, 15));
            wh.addItem(new StockItem("NB-02", "Notebook 2", Category.COMPUTER, 20));
            wh.addItem(new StockItem("MN-01", "Monitor", Category.DISPLAY, 12));

            List<StockItem> computers = wh.findByCategory(Category.COMPUTER);
            List<StockItem> networks = wh.findByCategory(Category.NETWORK);

            if (computers.size() == 2 && networks.isEmpty()) {
                System.out.println("PASS 20: Warehouse.findByCategory: найдено 2 COMPUTER, NETWORK пуст");
                pass++;
            } else {
                System.out.println("FAIL 20: Неверное количество найденных позиций");
            }
        } catch (Exception e) {
            System.out.println("FAIL 20: Неожиданное исключение: " + e.getMessage());
        }

        // --- 21. Warehouse.findByCategory: возврат независимой копии (R5) ---
        try {
            Warehouse wh = new Warehouse();
            wh.addItem(new StockItem("NB-01", "Notebook", Category.COMPUTER, 15));
            List<StockItem> list = wh.findByCategory(Category.COMPUTER);
            list.clear(); // Модифицируем внешний список
            if (wh.itemsCount() == 1 && wh.findByCategory(Category.COMPUTER).size() == 1) {
                System.out.println("PASS 21: Warehouse.findByCategory: очистка внешней копии не влияет на склад (R5)");
                pass++;
            } else {
                System.out.println("FAIL 21: Внутреннее состояние склада было повреждено внешней модификацией");
            }
        } catch (Exception e) {
            System.out.println("FAIL 21: Неожиданное исключение: " + e.getMessage());
        }

        // --- 22. Warehouse.totalsByCategory: агрегация остатков (TODO 7) ---
        try {
            Warehouse wh = new Warehouse();
            wh.addItem(new StockItem("NB-01", "Notebook", Category.COMPUTER, 12));
            wh.addItem(new StockItem("MN-01", "Monitor", Category.DISPLAY, 7));
            wh.addItem(new StockItem("KB-01", "Keyboard", Category.PERIPHERAL, 20));

            Map<Category, Integer> totals = wh.totalsByCategory();
            if (totals.size() == 3 &&
                totals.get(Category.COMPUTER) == 12 &&
                totals.get(Category.DISPLAY) == 7 &&
                totals.get(Category.PERIPHERAL) == 20) {
                System.out.println("PASS 22: Warehouse.totalsByCategory: корректная агрегация по 3 категориям");
                pass++;
            } else {
                System.out.println("FAIL 22: Неверные суммы по категориям: " + totals);
            }
        } catch (Exception e) {
            System.out.println("FAIL 22: Неожиданное исключение: " + e.getMessage());
        }

        // --- 23. Вариант 1 (Часть А): Граничное условие decrease ровно до порога 5 ---
        try {
            StockItem item = new StockItem("NB-01", "Notebook", Category.COMPUTER, 10);
            item.decrease(5); // 10 - 5 = 5 (порог включён)
            if (item.getQuantity() == 5) {
                System.out.println("PASS 23: Вариант 1 (Часть А): Граничное значение decrease(5) при остатке 10 -> ровно 5");
                pass++;
            } else {
                System.out.println("FAIL 23: Неверный остаток: " + item.getQuantity());
            }
        } catch (Exception e) {
            System.out.println("FAIL 23: Неожиданное исключение: " + e.getMessage());
        }

        // --- 24. Вариант 1 (Часть А): Нарушение минимального резерва на 1 единицу ---
        try {
            StockItem item = new StockItem("NB-01", "Notebook", Category.COMPUTER, 5);
            item.decrease(1); // 5 - 1 = 4 < 5 -> IAE
            System.out.println("FAIL 24: Ожидался IllegalArgumentException при decrease(1) из остатка 5");
        } catch (IllegalArgumentException e) {
            System.out.println("PASS 24: Вариант 1 (Часть А): decrease(1) из резерва 5 -> IAE (" + e.getMessage() + ")");
            pass++;
        } catch (Exception e) {
            System.out.println("FAIL 24: Неверный тип исключения: " + e);
        }

        // --- 25. Вариант 1 (Часть Б): addLowStockItems() поиск позиций с остатком < 10 ---
        try {
            Warehouse wh = new Warehouse();
            wh.addItem(new StockItem("NB-01", "Notebook", Category.COMPUTER, 12));
            wh.addItem(new StockItem("MN-01", "Monitor", Category.DISPLAY, 7)); // < 10
            wh.addItem(new StockItem("KB-01", "Keyboard", Category.PERIPHERAL, 20));
            wh.addItem(new StockItem("SW-01", "Switch", Category.NETWORK, 5)); // < 10

            List<StockItem> lowStock = wh.addLowStockItems();
            if (lowStock.size() == 2) {
                System.out.println("PASS 25: Вариант 1 (Часть Б): wh.addLowStockItems() -> найдено 2 позиции (< 10)");
                pass++;
            } else {
                System.out.println("FAIL 25: Ожидалось 2 позиции, получено: " + lowStock.size());
            }
        } catch (Exception e) {
            System.out.println("FAIL 25: Неожиданное исключение: " + e.getMessage());
        }

        // --- 26. Вариант 1 (Часть Б): Статический метод Warehouse.addLowStockItems(wh) и null-проверка ---
        try {
            Warehouse wh = new Warehouse();
            wh.addItem(new StockItem("MN-01", "Monitor", Category.DISPLAY, 6)); // < 10
            List<StockItem> list1 = Warehouse.addLowStockItems(wh);
            List<StockItem> list2 = Warehouse.addLowStockItems(null);

            if (list1.size() == 1 && list2.isEmpty()) {
                System.out.println("PASS 26: Вариант 1 (Часть Б): Warehouse.addLowStockItems(wh) и null-safety");
                pass++;
            } else {
                System.out.println("FAIL 26: Ошибка в статическом методе addLowStockItems");
            }
        } catch (Exception e) {
            System.out.println("FAIL 26: Неожиданное исключение: " + e.getMessage());
        }

        System.out.println("--------------------------------------------------");
        System.out.printf("Итог Unit-тестов: %d / %d PASS%n", pass, totalTests);
        System.out.println("--------------------------------------------------\n");

        // --- РЕЖИМ 2: Data-Driven тестирование (sample.csv) ---
        runDataDrivenTests();
    }

    /**
     * Data-driven режим тестирования: чтение файла data/sample.csv.
     */
    private static void runDataDrivenTests() {
        System.out.println("=== РЕЖИМ 2: Data-Driven тестирование (data/sample.csv) ===");
        Path[] possiblePaths = new Path[] {
            Paths.get("data", "sample.csv"),
            Paths.get("starter_project", "data", "sample.csv"),
            Paths.get("practice_9", "starter_project", "data", "sample.csv"),
            Paths.get("..", "data", "sample.csv"),
            Paths.get("..", "starter_project", "data", "sample.csv")
        };
        Path csvPath = null;
        for (Path p : possiblePaths) {
            if (Files.exists(p)) {
                csvPath = p;
                break;
            }
        }

        if (csvPath == null) {
            System.out.println("Файл sample.csv не найден ни по одному из стандартных путей.");
            return;
        }

        try {
            List<String> lines = Files.readAllLines(csvPath);
            Warehouse wh = new Warehouse();
            int passed = 0;
            int totalLines = 0;

            for (String rawLine : lines) {
                String line = rawLine.trim();
                if (line.isEmpty() || line.startsWith("#") || line.startsWith("code;")) {
                    continue; // Пропускаем заголовок и комментарии
                }

                totalLines++;
                String[] parts = line.split(";");
                if (parts.length < 4) {
                    System.out.printf("FAIL data/%02d: неверный формат строки: %s%n", totalLines, line);
                    continue;
                }

                String code = parts[0].trim();
                String name = parts[1].trim();
                String catStr = parts[2].trim();
                String qtyStr = parts[3].trim();
                String expected = (parts.length > 4) ? parts[4].trim() : "OK";

                try {
                    Category category = Category.valueOf(catStr);
                    int quantity = Integer.parseInt(qtyStr);
                    StockItem item = new StockItem(code, name, category, quantity);
                    wh.addItem(item);

                    if (expected.startsWith("OK")) {
                        System.out.printf("PASS data/%02d: Добавлен [%s] %s, остаток: %d (ожидалось: %s)%n",
                                totalLines, code, name, item.getQuantity(), expected);
                        passed++;
                    } else {
                        System.out.printf("FAIL data/%02d: Ожидалась ошибка %s, но позиция добавлена%n",
                                totalLines, expected);
                    }
                } catch (Exception e) {
                    if (expected.startsWith("SKIP") || expected.startsWith("FAIL")) {
                        System.out.printf("PASS data/%02d: Ожидаемый пропуск [%s]: %s (%s)%n",
                                totalLines, code, e.getMessage(), expected);
                        passed++;
                    } else {
                        System.out.printf("FAIL data/%02d: Неожиданная ошибка для [%s]: %s%n",
                                totalLines, code, e.getMessage());
                    }
                }
            }

            System.out.println("--------------------------------------------------");
            System.out.printf("Итог Data-Driven: %d / %d PASS%n", passed, totalLines);
            System.out.println("Позиций на складе: " + wh.itemsCount());
            System.out.println("Суммарное количество единиц (Вариант 4): " + wh.addTotalQuantity());
            System.out.println("Сводка по категориям: " + wh.totalsByCategory());
            System.out.println("--------------------------------------------------\n");

        } catch (Exception e) {
            System.out.println("Ошибка чтения файла данных: " + e.getMessage());
        }
    }

    /**
     * Интерактивный режим консоли для демонстрации на защите (показатели таблицы оценивания).
     */
    private static void runInteractiveMode() {
        Scanner scanner = new Scanner(System.in);
        Warehouse wh = new Warehouse();

        System.out.println("==================================================");
        System.out.println("   ИНТЕРАКТИВНЫЙ РЕЖИМ СКЛАДСКОГО УЧЁТА (ПР9)");
        System.out.println("   Команды:");
        System.out.println("     add <code> <name> <category> <qty>   - добавить позицию (напр. add NB-01 Laptop COMPUTER 15)");
        System.out.println("     receive <code> <qty>                 - приход товара на склад");
        System.out.println("     issue <code> <qty>                   - выдача товара со склада (мин. резерв 10)");
        System.out.println("     find <category>                      - поиск позиций по категории");
        System.out.println("     totals                               - сводка количества по категориям");
        System.out.println("     totalqty                             - суммарное количество всех позиций (Вариант 4)");
        System.out.println("     list                                 - отобразить все позиции склада");
        System.out.println("     movements                            - журнал операций (StockMovement)");
        System.out.println("     exit                                 - выход из интерактивного режима");
        System.out.println("==================================================");
        System.out.print("> ");

        while (scanner.hasNextLine()) {
            String line = scanner.nextLine().trim();
            if ("exit".equalsIgnoreCase(line) || line.isEmpty()) {
                break;
            }

            String[] tokens = line.split("\\s+", 2);
            String cmd = tokens[0].toLowerCase();
            String arg = (tokens.length > 1) ? tokens[1].trim() : "";

            try {
                switch (cmd) {
                    case "add" -> {
                        String[] parts = arg.split("\\s+");
                        if (parts.length < 4) {
                            System.out.println("Использование: add <code> <name> <category> <qty>");
                        } else {
                            String code = parts[0];
                            String name = parts[1];
                            Category category = Category.valueOf(parts[2].toUpperCase());
                            int qty = Integer.parseInt(parts[3]);
                            StockItem item = new StockItem(code, name, category, qty);
                            wh.addItem(item);
                            System.out.println("Успешно добавлено: " + item);
                        }
                    }
                    case "receive" -> {
                        String[] parts = arg.split("\\s+");
                        if (parts.length < 2) {
                            System.out.println("Использование: receive <code> <qty>");
                        } else {
                            String code = parts[0];
                            int qty = Integer.parseInt(parts[1]);
                            wh.receive(code, qty);
                            System.out.println("Приход выполнен: " + wh.getItem(code));
                        }
                    }
                    case "issue" -> {
                        String[] parts = arg.split("\\s+");
                        if (parts.length < 2) {
                            System.out.println("Использование: issue <code> <qty>");
                        } else {
                            String code = parts[0];
                            int qty = Integer.parseInt(parts[1]);
                            wh.issue(code, qty);
                            System.out.println("Выдача выполнена: " + wh.getItem(code));
                        }
                    }
                    case "find" -> {
                        if (arg.isEmpty()) {
                            System.out.println("Использование: find <category>");
                        } else {
                            Category c = Category.valueOf(arg.toUpperCase());
                            List<StockItem> found = wh.findByCategory(c);
                            System.out.printf("Найдено позиций категории %s (%d):%n", c, found.size());
                            for (StockItem si : found) {
                                System.out.println(" - " + si);
                            }
                        }
                    }
                    case "totals" -> {
                        System.out.println("Сводка остатков по категориям: " + wh.totalsByCategory());
                    }
                    case "totalqty" -> {
                        System.out.println("Суммарное количество оборудования на складе: " + wh.addTotalQuantity());
                    }
                    case "list" -> {
                        System.out.printf("Каталог оборудования (%d позиций):%n", wh.itemsCount());
                        for (StockItem si : wh.getAllItems()) {
                            System.out.println(" - " + si);
                        }
                    }
                    case "movements" -> {
                        System.out.printf("Журнал операций (%d записей):%n", wh.movementsCount());
                        for (StockMovement sm : wh.getAllMovements()) {
                            System.out.println(" - " + sm);
                        }
                    }
                    default -> System.out.println("Неизвестная команда: " + cmd);
                }
            } catch (Exception e) {
                System.out.println("Ошибка (" + e.getClass().getSimpleName() + "): " + e.getMessage());
            }

            System.out.print("> ");
        }
    }
}
