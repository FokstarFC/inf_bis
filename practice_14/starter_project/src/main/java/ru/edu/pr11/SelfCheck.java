package ru.edu.pr11;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;

/**
 * Тестовый раннер без Maven для Практической работы №14.
 * Включает:
 * 1. 22 unit-проверки (18 базовых + 4 проверки Варианта 4);
 * 2. Data-driven режим чтения data/sample.csv;
 * 3. Интерактивный режим (--interactive) чтения пути к CSV-файлу из System.in.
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
        System.out.println("   ПРАКТИЧЕСКАЯ РАБОТА №14. ТЕСТЫ SELFCHECK");
        System.out.println("   Вариант 4 (ЭФБО-12-25, Аниканов Никита)");
        System.out.println("==================================================\n");

        System.out.println("=== РЕЖИМ 1: Unit-проверки (18 базовых + Вариант 4) ===");
        int pass = 0;
        int totalTests = 22;

        // 1. EmployeePerformance: создание record с корректными данными
        try {
            EmployeePerformance p = new EmployeePerformance(100000, 90, 4, 2);
            if (Math.abs(p.salary() - 100000) < 0.01 && Math.abs(p.kpiPercent() - 90) < 0.01
                    && p.rating() == 4 && p.years() == 2) {
                System.out.println("PASS 01: EmployeePerformance record создан, accessor-методы работают");
                pass++;
            } else {
                System.out.println("FAIL 01: неверные значения полей record");
            }
        } catch (Exception e) {
            System.out.println("FAIL 01: " + e.getMessage());
        }

        // 2. BonusCalculator.calculate: типовой случай (kpi=90 по Варианту 4 -> 15000)
        try {
            BonusCalculator calc = new BonusCalculator();
            double actual = calc.calculate(new EmployeePerformance(100000, 90, 4, 2));
            if (Math.abs(actual - 15000.0) < 0.01) {
                System.out.println("PASS 02: calculate(100000, 90, 4, 2) -> 15000.0");
                pass++;
            } else {
                System.out.println("FAIL 02: ожидалось 15000.0, получено " + actual);
            }
        } catch (Exception e) {
            System.out.println("FAIL 02: " + e.getMessage());
        }

        // 3. BonusCalculator.calculate: kpi ниже порога (89.99 -> базовый 0.05 = 5000)
        try {
            BonusCalculator calc = new BonusCalculator();
            double actual = calc.calculate(new EmployeePerformance(100000, 89.99, 4, 2));
            if (Math.abs(actual - 5000.0) < 0.01) {
                System.out.println("PASS 03: calculate(kpi=89.99 < 90) -> 5000.0 (базовый 0.05)");
                pass++;
            } else {
                System.out.println("FAIL 03: ожидалось 5000.0, получено " + actual);
            }
        } catch (Exception e) {
            System.out.println("FAIL 03: " + e.getMessage());
        }

        // 4. BonusCalculator.calculate: kpi ровно на границе (90.00 -> повышенный 0.15 = 15000, R3)
        try {
            BonusCalculator calc = new BonusCalculator();
            double actual = calc.calculate(new EmployeePerformance(100000, 90.00, 4, 2));
            if (Math.abs(actual - 15000.0) < 0.01) {
                System.out.println("PASS 04: calculate(kpi=90.00) -> 15000.0 (граница включена, R3)");
                pass++;
            } else {
                System.out.println("FAIL 04: ожидалось 15000.0, получено " + actual);
            }
        } catch (Exception e) {
            System.out.println("FAIL 04: " + e.getMessage());
        }

        // 5. BonusCalculator.calculate: rating=5 -> надбавка 0.05 (20000)
        try {
            BonusCalculator calc = new BonusCalculator();
            double actual = calc.calculate(new EmployeePerformance(100000, 90, 5, 2));
            if (Math.abs(actual - 20000.0) < 0.01) {
                System.out.println("PASS 05: calculate(rating=5) -> 20000.0 (надбавка +0.05)");
                pass++;
            } else {
                System.out.println("FAIL 05: ожидалось 20000.0, получено " + actual);
            }
        } catch (Exception e) {
            System.out.println("FAIL 05: " + e.getMessage());
        }

        // 6. BonusCalculator.calculate: years=6 -> надбавка 0.02 (17000)
        try {
            BonusCalculator calc = new BonusCalculator();
            double actual = calc.calculate(new EmployeePerformance(100000, 90, 4, 6));
            if (Math.abs(actual - 17000.0) < 0.01) {
                System.out.println("PASS 06: calculate(years=6) -> 17000.0 (надбавка +0.02)");
                pass++;
            } else {
                System.out.println("FAIL 06: ожидалось 17000.0, получено " + actual);
            }
        } catch (Exception e) {
            System.out.println("FAIL 06: " + e.getMessage());
        }

        // 7. BonusCalculator.calculate: полный набор (kpi=90, rating=5, years=6 -> 22000)
        try {
            BonusCalculator calc = new BonusCalculator();
            double actual = calc.calculate(new EmployeePerformance(100000, 90, 5, 6));
            if (Math.abs(actual - 22000.0) < 0.01) {
                System.out.println("PASS 07: calculate(полный набор 0.15+0.05+0.02) -> 22000.0");
                pass++;
            } else {
                System.out.println("FAIL 07: ожидалось 22000.0, получено " + actual);
            }
        } catch (Exception e) {
            System.out.println("FAIL 07: " + e.getMessage());
        }

        // 8. BonusCalculator.calculate: salary=-1 -> IllegalArgumentException (R2)
        try {
            new BonusCalculator().calculate(new EmployeePerformance(-1, 90, 4, 2));
            System.out.println("FAIL 08: ожидалось IAE для salary=-1");
        } catch (IllegalArgumentException e) {
            System.out.println("PASS 08: calculate(salary=-1) -> IAE (" + e.getMessage() + ")");
            pass++;
        }

        // 9. BonusCalculator.calculate: kpi=-1 -> IllegalArgumentException (R2)
        try {
            new BonusCalculator().calculate(new EmployeePerformance(100000, -1, 4, 2));
            System.out.println("FAIL 09: ожидалось IAE для kpi=-1");
        } catch (IllegalArgumentException e) {
            System.out.println("PASS 09: calculate(kpi=-1) -> IAE (" + e.getMessage() + ")");
            pass++;
        }

        // 10. BonusCalculator.calculate: rating=0 -> IllegalArgumentException (R2)
        try {
            new BonusCalculator().calculate(new EmployeePerformance(100000, 90, 0, 2));
            System.out.println("FAIL 10: ожидалось IAE для rating=0");
        } catch (IllegalArgumentException e) {
            System.out.println("PASS 10: calculate(rating=0) -> IAE (" + e.getMessage() + ")");
            pass++;
        }

        // 11. BonusCalculator.calculate: rating=6 -> IllegalArgumentException (R2)
        try {
            new BonusCalculator().calculate(new EmployeePerformance(100000, 90, 6, 2));
            System.out.println("FAIL 11: ожидалось IAE для rating=6");
        } catch (IllegalArgumentException e) {
            System.out.println("PASS 11: calculate(rating=6) -> IAE (" + e.getMessage() + ")");
            pass++;
        }

        // 12. BonusCalculator.calculate: years=-1 -> IllegalArgumentException (R2)
        try {
            new BonusCalculator().calculate(new EmployeePerformance(100000, 90, 4, -1));
            System.out.println("FAIL 12: ожидалось IAE для years=-1");
        } catch (IllegalArgumentException e) {
            System.out.println("PASS 12: calculate(years=-1) -> IAE (" + e.getMessage() + ")");
            pass++;
        }

        // 13. BonusCalculator.calculate: salary=0 -> успех, премия 0.0
        try {
            double actual = new BonusCalculator().calculate(new EmployeePerformance(0, 90, 4, 2));
            if (Math.abs(actual - 0.0) < 0.01) {
                System.out.println("PASS 13: calculate(salary=0) -> 0.0 (допустимая граница)");
                pass++;
            } else {
                System.out.println("FAIL 13: получено " + actual);
            }
        } catch (Exception e) {
            System.out.println("FAIL 13: " + e.getMessage());
        }

        // 14. Независимость проверок (R4): повторные вызовы на новых экземплярах дают идентичный результат
        try {
            double r1 = new BonusCalculator().calculate(new EmployeePerformance(100000, 95, 4, 2));
            double r2 = new BonusCalculator().calculate(new EmployeePerformance(100000, 95, 4, 2));
            if (Math.abs(r1 - r2) < 0.01 && Math.abs(r1 - 15000.0) < 0.01) {
                System.out.println("PASS 14: Независимость проверок (R4): каждый вызов использует свои данные");
                pass++;
            } else {
                System.out.println("FAIL 14: результаты разошлись");
            }
        } catch (Exception e) {
            System.out.println("FAIL 14: " + e.getMessage());
        }

        // 15. Отдельная проверка дефекта kpi > 100 (R5)
        try {
            new BonusCalculator().calculate(new EmployeePerformance(100000, 101, 4, 2));
            System.out.println("FAIL 15: ожидалось IAE для kpi=101");
        } catch (IllegalArgumentException e) {
            System.out.println("PASS 15: Отдельная проверка дефекта kpi=101 -> IAE (R5)");
            pass++;
        }

        // 16. Параметризованная проверка границы KPI (имитация @CsvSource в SelfCheck)
        try {
            double[] kpis = {0.0, 80.0, 85.0, 89.99, 90.0, 90.01, 100.0};
            double[] exps = {5000.0, 5000.0, 5000.0, 5000.0, 15000.0, 15000.0, 15000.0};
            boolean allMatch = true;
            BonusCalculator calc = new BonusCalculator();
            for (int i = 0; i < kpis.length; i++) {
                double actual = calc.calculate(new EmployeePerformance(100000, kpis[i], 4, 2));
                if (Math.abs(actual - exps[i]) >= 0.01) {
                    allMatch = false;
                }
            }
            if (allMatch) {
                System.out.println("PASS 16: Серия граничных значений KPI (0..100, граница 90) -> все совпали");
                pass++;
            } else {
                System.out.println("FAIL 16: расхождение в граничной серии KPI");
            }
        } catch (Exception e) {
            System.out.println("FAIL 16: " + e.getMessage());
        }

        // 17. Граница стажа years=5 vs years=6 (надбавка только при years > 5)
        try {
            BonusCalculator calc = new BonusCalculator();
            double y5 = calc.calculate(new EmployeePerformance(100000, 90, 4, 5));
            double y6 = calc.calculate(new EmployeePerformance(100000, 90, 4, 6));
            if (Math.abs(y5 - 15000.0) < 0.01 && Math.abs(y6 - 17000.0) < 0.01) {
                System.out.println("PASS 17: Граница стажа years=5 (15000) vs years=6 (17000) -> OK");
                pass++;
            } else {
                System.out.println("FAIL 17: y5=" + y5 + ", y6=" + y6);
            }
        } catch (Exception e) {
            System.out.println("FAIL 17: " + e.getMessage());
        }

        // 18. Композиция коэффициентов (R1): базовый (0.05) + рейтинг (0.05) + стаж (0.02) = 0.12
        try {
            double actual = new BonusCalculator().calculate(new EmployeePerformance(100000, 70, 5, 6));
            if (Math.abs(actual - 12000.0) < 0.01) {
                System.out.println("PASS 18: Композиция коэффициентов R1 (0.05+0.05+0.02) -> 12000.0");
                pass++;
            } else {
                System.out.println("FAIL 18: ожидалось 12000.0, получено " + actual);
            }
        } catch (Exception e) {
            System.out.println("FAIL 18: " + e.getMessage());
        }

        // 19. Вариант 4 (Часть А): kpi=80.00 и kpi=85.00 при новом пороге 90 дают базовый коэффициент 0.05 (5000)
        try {
            BonusCalculator calc = new BonusCalculator();
            double b80 = calc.calculate(new EmployeePerformance(100000, 80.00, 4, 2));
            double b85 = calc.calculate(new EmployeePerformance(100000, 85.00, 4, 2));
            if (Math.abs(b80 - 5000.0) < 0.01 && Math.abs(b85 - 5000.0) < 0.01) {
                System.out.println("PASS 19: Вариант 4 (Часть А): kpi=80.00 и kpi=85.00 (< 90) -> 5000.0 (базовый)");
                pass++;
            } else {
                System.out.println("FAIL 19: b80=" + b80 + ", b85=" + b85);
            }
        } catch (Exception e) {
            System.out.println("FAIL 19: " + e.getMessage());
        }

        // 20. Вариант 4 (Часть А): граница 89.99 (5000) vs 90.00 (15000)
        try {
            BonusCalculator calc = new BonusCalculator();
            double bBelow = calc.calculate(new EmployeePerformance(100000, 89.99, 4, 2));
            double bAt = calc.calculate(new EmployeePerformance(100000, 90.00, 4, 2));
            if (Math.abs(bBelow - 5000.0) < 0.01 && Math.abs(bAt - 15000.0) < 0.01) {
                System.out.println("PASS 20: Вариант 4 (Часть А): граница KPI 89.99 (5000) != 90.00 (15000)");
                pass++;
            } else {
                System.out.println("FAIL 20: bBelow=" + bBelow + ", bAt=" + bAt);
            }
        } catch (Exception e) {
            System.out.println("FAIL 20: " + e.getMessage());
        }

        // 21. Вариант 4 (Часть Б): addKpiBoundaryTest(90.0) -> true (актуальная граница 90)
        try {
            if (addKpiBoundaryTest(90.0)) {
                System.out.println("PASS 21: Вариант 4 (Часть Б): addKpiBoundaryTest(90.0) -> true (89.99=5000, 90.00=15000, 90.01=15000)");
                pass++;
            } else {
                System.out.println("FAIL 21: addKpiBoundaryTest(90.0) вернул false");
            }
        } catch (Exception e) {
            System.out.println("FAIL 21: " + e.getMessage());
        }

        // 22. Вариант 4 (Часть Б): addKpiBoundaryTest(80.0) -> false (старая граница 80 больше не действует)
        try {
            if (!addKpiBoundaryTest(80.0)) {
                System.out.println("PASS 22: Вариант 4 (Часть Б): addKpiBoundaryTest(80.0) -> false (старая граница 80 отклонена)");
                pass++;
            } else {
                System.out.println("FAIL 22: addKpiBoundaryTest(80.0) ошибочно вернул true");
            }
        } catch (Exception e) {
            System.out.println("FAIL 22: " + e.getMessage());
        }

        System.out.println("--------------------------------------------------");
        System.out.printf("Итог Unit-тестов: %d / %d PASS%n", pass, totalTests);
        System.out.println("--------------------------------------------------\n");

        runDataDrivenTests();
    }

    /**
     * Вариант 4 (Часть Б): проверка границы KPI — для boundary - 0.01 возвращается базовый
     * коэффициент (5000), для boundary и boundary + 0.01 — повышенный (15000).
     */
    public static boolean addKpiBoundaryTest(double boundary) {
        BonusCalculator calc = new BonusCalculator();
        double below = calc.calculate(new EmployeePerformance(100000, boundary - 0.01, 4, 2));
        double at = calc.calculate(new EmployeePerformance(100000, boundary, 4, 2));
        double above = calc.calculate(new EmployeePerformance(100000, boundary + 0.01, 4, 2));
        return Math.abs(below - 5000.0) < 0.01
                && Math.abs(at - 15000.0) < 0.01
                && Math.abs(above - 15000.0) < 0.01;
    }

    private static void runDataDrivenTests() {
        System.out.println("=== РЕЖИМ 2: Data-Driven тестирование (data/sample.csv) ===");
        String[] candidatePaths = {
            "data/sample.csv",
            "starter_project/data/sample.csv",
            "practice_14/starter_project/data/sample.csv",
            "practice_14/data/sample.csv",
            "../data/sample.csv"
        };

        Path file = null;
        for (String p : candidatePaths) {
            Path candidate = Path.of(p);
            if (Files.exists(candidate)) {
                file = candidate;
                break;
            }
        }

        if (file == null) {
            System.out.println("FAIL: Файл data/sample.csv не найден.");
            return;
        }

        processCsvFile(file, true);
    }

    private static void processCsvFile(Path file, boolean checkExpected) {
        if (!Files.exists(file) || !Files.isRegularFile(file)) {
            System.out.println("Ошибка: файл не найден -> " + file);
            return;
        }

        BonusCalculator calc = new BonusCalculator();
        int passed = 0;
        int total = 0;

        try {
            List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
            for (int i = 0; i < lines.size(); i++) {
                int lineNumber = i + 1;
                String line = lines.get(i).trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                if (lineNumber == 1 && line.startsWith("salary;kpi")) {
                    continue;
                }

                String[] parts = line.split(";", -1);
                if (parts.length < 4) {
                    System.out.printf("FAIL строка %d: неверный формат (%s)%n", lineNumber, line);
                    continue;
                }

                double salary = Double.parseDouble(parts[0].trim());
                double kpi = Double.parseDouble(parts[1].trim());
                int rating = Integer.parseInt(parts[2].trim());
                int years = Integer.parseInt(parts[3].trim());
                String expected = (parts.length >= 5) ? parts[4].trim() : "";
                total++;

                try {
                    double bonus = calc.calculate(new EmployeePerformance(salary, kpi, rating, years));
                    if (checkExpected && !expected.isEmpty()) {
                        if (!"FAIL".equalsIgnoreCase(expected)
                                && Math.abs(bonus - Double.parseDouble(expected)) < 0.01) {
                            System.out.printf("PASS data/%02d: sal=%.0f kpi=%.2f rat=%d yrs=%d -> %.1f (ожидалось: %s)%n",
                                    total, salary, kpi, rating, years, bonus, expected);
                            passed++;
                        } else {
                            System.out.printf("FAIL data/%02d: получено %.1f, ожидалось %s%n", total, bonus, expected);
                        }
                    } else {
                        System.out.printf("Строка %02d: sal=%.0f kpi=%.2f rat=%d yrs=%d -> премия=%.2f%n",
                                total, salary, kpi, rating, years, bonus);
                    }
                } catch (IllegalArgumentException e) {
                    if (checkExpected && !expected.isEmpty()) {
                        if ("FAIL".equalsIgnoreCase(expected)) {
                            System.out.printf("PASS data/%02d: sal=%.0f kpi=%.2f rat=%d yrs=%d -> FAIL (%s)%n",
                                    total, salary, kpi, rating, years, e.getMessage());
                            passed++;
                        } else {
                            System.out.printf("FAIL data/%02d: неожиданное исключение %s (ожидалось %s)%n",
                                    total, e.getMessage(), expected);
                        }
                    } else {
                        System.out.printf("Строка %02d: sal=%.0f kpi=%.2f rat=%d yrs=%d -> ОТКЛОНЕНО (%s)%n",
                                total, salary, kpi, rating, years, e.getMessage());
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("Ошибка чтения файла: " + e.getMessage());
            return;
        }

        if (checkExpected) {
            System.out.println("--------------------------------------------------");
            System.out.printf("Итог Data-Driven: %d / %d PASS%n", passed, total);
            System.out.println("--------------------------------------------------\n");
        }
    }

    private static void runInteractiveMode() {
        Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8);

        System.out.println("==================================================");
        System.out.println("   ИНТЕРАКТИВНЫЙ РЕЖИМ РАСЧЁТА ПРЕМИИ (ПР14)");
        System.out.println("   Вариант 4 (ЭФБО-12-25, Аниканов Никита)");
        System.out.println("   Введите путь к CSV-файлу (например, data/sample.csv)");
        System.out.println("   Для выхода введите 'exit'");
        System.out.println("==================================================");

        while (true) {
            System.out.print("\nПуть к CSV-файлу > ");
            if (!scanner.hasNextLine()) {
                break;
            }
            String input = scanner.nextLine().trim();
            if (input.startsWith("\uFEFF")) {
                input = input.substring(1).trim();
            }
            if (input.isEmpty() || "exit".equalsIgnoreCase(input) || "quit".equalsIgnoreCase(input)) {
                System.out.println("Завершение интерактивного режима.");
                break;
            }
            processCsvFile(Path.of(input), false);
        }
    }
}
