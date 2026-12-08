package ru.edu.pr07;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

/**
 * Тестовый раннер и демонстрационный модуль для Практической работы №10.
 * Включает:
 * 1. 22 unit-проверки (18 базовых + 4 проверки Варианта 4);
 * 2. Data-driven режим чтения файла data/sample.csv;
 * 3. Интерактивную консоль для защиты работы перед преподавателем.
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
        System.out.println("   ПРАКТИЧЕСКАЯ РАБОТА №10. ТЕСТЫ SELFCHECK");
        System.out.println("   Вариант 4 (ЭФБО-12-25, Аниканов Никита)");
        System.out.println("==================================================\n");

        System.out.println("=== РЕЖИМ 1: Unit-проверки (18 базовых + Вариант 4) ===");
        int pass = 0;
        int totalTests = 22;

        DeliveryPolicyFactory factory = new DeliveryPolicyFactory();
        DeliveryService service = new DeliveryService(factory);

        // --- 1. PickupPolicy.supports: Любой запрос -> true ---
        try {
            PickupPolicy pickup = new PickupPolicy();
            DeliveryRequest req = new DeliveryRequest(DeliveryType.PICKUP, 10, 50, 5000);
            if (pickup.supports(req)) {
                System.out.println("PASS 01: PickupPolicy.supports: любой запрос -> true (всегда)");
                pass++;
            } else {
                System.out.println("FAIL 01: PickupPolicy.supports вернул false");
            }
        } catch (Exception e) {
            System.out.println("FAIL 01: Исключение: " + e.getMessage());
        }

        // --- 2. PickupPolicy.calculateCost: Любой запрос -> 0.0 ---
        try {
            PickupPolicy pickup = new PickupPolicy();
            DeliveryRequest req = new DeliveryRequest(DeliveryType.PICKUP, 100, 100, 100000);
            if (Math.abs(pickup.calculateCost(req) - 0.0) < 0.001) {
                System.out.println("PASS 02: PickupPolicy.calculateCost: любой запрос -> 0.0 (всегда)");
                pass++;
            } else {
                System.out.println("FAIL 02: PickupPolicy.calculateCost вернул не 0.0");
            }
        } catch (Exception e) {
            System.out.println("FAIL 02: Исключение: " + e.getMessage());
        }

        // --- 3. StandardCourierPolicy.supports: STANDARD, weight 15 -> true ---
        try {
            StandardCourierPolicy std = new StandardCourierPolicy();
            DeliveryRequest req = new DeliveryRequest(DeliveryType.STANDARD, 10, 15, 2000);
            if (std.supports(req)) {
                System.out.println("PASS 03: StandardCourierPolicy.supports: STANDARD, weight 15 -> true (лимит R6 <= 20 кг)");
                pass++;
            } else {
                System.out.println("FAIL 03: StandardCourierPolicy.supports вернул false при weight <= 20");
            }
        } catch (Exception e) {
            System.out.println("FAIL 03: Исключение: " + e.getMessage());
        }

        // --- 4. StandardCourierPolicy.supports: EXPRESS -> false ---
        try {
            StandardCourierPolicy std = new StandardCourierPolicy();
            DeliveryRequest req = new DeliveryRequest(DeliveryType.EXPRESS, 10, 5, 2000);
            if (!std.supports(req)) {
                System.out.println("PASS 04: StandardCourierPolicy.supports: EXPRESS -> false (не STANDARD)");
                pass++;
            } else {
                System.out.println("FAIL 04: StandardCourierPolicy.supports вернул true для типа EXPRESS");
            }
        } catch (Exception e) {
            System.out.println("FAIL 04: Исключение: " + e.getMessage());
        }

        // --- 5. StandardCourierPolicy.supports: STANDARD, weight 25 -> false (R6 <= 20 кг) ---
        try {
            StandardCourierPolicy std = new StandardCourierPolicy();
            DeliveryRequest req = new DeliveryRequest(DeliveryType.STANDARD, 10, 25, 2000);
            if (!std.supports(req)) {
                System.out.println("PASS 05: StandardCourierPolicy.supports: weight 25 -> false (превышает 20 кг по R6)");
                pass++;
            } else {
                System.out.println("FAIL 05: StandardCourierPolicy.supports вернул true при весе > 20 кг");
            }
        } catch (Exception e) {
            System.out.println("FAIL 05: Исключение: " + e.getMessage());
        }

        // --- 6. StandardCourierPolicy.calculateCost: distance 12, weight 4.5 -> max(500, 600) = 600.0 ---
        try {
            StandardCourierPolicy std = new StandardCourierPolicy();
            DeliveryRequest req = new DeliveryRequest(DeliveryType.STANDARD, 12, 4.5, 12000);
            double cost = std.calculateCost(req);
            if (Math.abs(cost - 600.0) < 0.001) {
                System.out.println("PASS 06: StandardCourierPolicy.calculateCost: dist 12 -> 600.0 (max(500, 12*50))");
                pass++;
            } else {
                System.out.println("FAIL 06: Неверная стоимость: " + cost + ", ожидалось 600.0");
            }
        } catch (Exception e) {
            System.out.println("FAIL 06: Исключение: " + e.getMessage());
        }

        // --- 7. StandardCourierPolicy.calculateCost: distance 5 -> max(500, 250) = 500.0 ---
        try {
            StandardCourierPolicy std = new StandardCourierPolicy();
            DeliveryRequest req = new DeliveryRequest(DeliveryType.STANDARD, 5, 1.0, 500);
            double cost = std.calculateCost(req);
            if (Math.abs(cost - 500.0) < 0.001) {
                System.out.println("PASS 07: StandardCourierPolicy.calculateCost: dist 5 -> 500.0 (минимум)");
                pass++;
            } else {
                System.out.println("FAIL 07: Неверная стоимость: " + cost + ", ожидалось 500.0");
            }
        } catch (Exception e) {
            System.out.println("FAIL 07: Исключение: " + e.getMessage());
        }

        // --- 8. ExpressPolicy.supports: EXPRESS, weight 5 -> true ---
        try {
            ExpressPolicy exp = new ExpressPolicy();
            DeliveryRequest req = new DeliveryRequest(DeliveryType.EXPRESS, 10, 5, 3000);
            if (exp.supports(req)) {
                System.out.println("PASS 08: ExpressPolicy.supports: EXPRESS, weight 5 -> true");
                pass++;
            } else {
                System.out.println("FAIL 08: ExpressPolicy.supports вернул false при weight <= 10");
            }
        } catch (Exception e) {
            System.out.println("FAIL 08: Исключение: " + e.getMessage());
        }

        // --- 9. ExpressPolicy.supports: EXPRESS, weight 15 -> false ---
        try {
            ExpressPolicy exp = new ExpressPolicy();
            DeliveryRequest req = new DeliveryRequest(DeliveryType.EXPRESS, 10, 15, 3000);
            if (!exp.supports(req)) {
                System.out.println("PASS 09: ExpressPolicy.supports: weight 15 -> false (превышает 10 кг)");
                pass++;
            } else {
                System.out.println("FAIL 09: ExpressPolicy.supports вернул true при весе > 10 кг");
            }
        } catch (Exception e) {
            System.out.println("FAIL 09: Исключение: " + e.getMessage());
        }

        // --- 10. ExpressPolicy.calculateCost: distance 5, weight 1.2, order 4000 -> 1540.0 (Вариант 4) ---
        try {
            ExpressPolicy exp = new ExpressPolicy();
            DeliveryRequest req = new DeliveryRequest(DeliveryType.EXPRESS, 5, 1.2, 4000);
            double cost = exp.calculateCost(req);
            // max(1500, 500) + 4000 * 0.01 = 1500 + 40 = 1540.0
            if (Math.abs(cost - 1540.0) < 0.001) {
                System.out.println("PASS 10: ExpressPolicy.calculateCost: dist 5, order 4000 -> 1540.0 (max(1500, 500) + 40)");
                pass++;
            } else {
                System.out.println("FAIL 10: Неверная стоимость: " + cost + ", ожидалось 1540.0");
            }
        } catch (Exception e) {
            System.out.println("FAIL 10: Исключение: " + e.getMessage());
        }

        // --- 11. ExpressPolicy.calculateCost: distance 20, weight 5, order 10000 -> 2100.0 ---
        try {
            ExpressPolicy exp = new ExpressPolicy();
            DeliveryRequest req = new DeliveryRequest(DeliveryType.EXPRESS, 20, 5.0, 10000);
            double cost = exp.calculateCost(req);
            // max(1000, 20*100) + 10000*0.01 = 2000 + 100 = 2100.0
            if (Math.abs(cost - 2100.0) < 0.001) {
                System.out.println("PASS 11: ExpressPolicy.calculateCost: dist 20, order 10000 -> 2100.0 (2000 + 100)");
                pass++;
            } else {
                System.out.println("FAIL 11: Неверная стоимость: " + cost + ", ожидалось 2100.0");
            }
        } catch (Exception e) {
            System.out.println("FAIL 11: Исключение: " + e.getMessage());
        }

        // --- 12. DeliveryPolicyFactory.get: STANDARD -> instanceof StandardCourierPolicy ---
        try {
            DeliveryPolicy p = factory.get(DeliveryType.STANDARD);
            if (p instanceof StandardCourierPolicy) {
                System.out.println("PASS 12: DeliveryPolicyFactory.get(STANDARD) -> StandardCourierPolicy");
                pass++;
            } else {
                System.out.println("FAIL 12: Неверный тип политики для STANDARD: " + p);
            }
        } catch (Exception e) {
            System.out.println("FAIL 12: Исключение: " + e.getMessage());
        }

        // --- 13. DeliveryPolicyFactory.get: EXPRESS -> instanceof ExpressPolicy ---
        try {
            DeliveryPolicy p = factory.get(DeliveryType.EXPRESS);
            if (p instanceof ExpressPolicy) {
                System.out.println("PASS 13: DeliveryPolicyFactory.get(EXPRESS) -> ExpressPolicy");
                pass++;
            } else {
                System.out.println("FAIL 13: Неверный тип политики для EXPRESS: " + p);
            }
        } catch (Exception e) {
            System.out.println("FAIL 13: Исключение: " + e.getMessage());
        }

        // --- 14. DeliveryPolicyFactory.get: PICKUP -> instanceof PickupPolicy ---
        try {
            DeliveryPolicy p = factory.get(DeliveryType.PICKUP);
            if (p instanceof PickupPolicy) {
                System.out.println("PASS 14: DeliveryPolicyFactory.get(PICKUP) -> PickupPolicy");
                pass++;
            } else {
                System.out.println("FAIL 14: Неверный тип политики для PICKUP: " + p);
            }
        } catch (Exception e) {
            System.out.println("FAIL 14: Исключение: " + e.getMessage());
        }

        // --- 15. DeliveryService.calculate: STANDARD, dist 12, weight 4.5, order 12000 -> 600.0 ---
        try {
            DeliveryRequest req = new DeliveryRequest(DeliveryType.STANDARD, 12, 4.5, 12000);
            double cost = service.calculate(req);
            if (Math.abs(cost - 600.0) < 0.001) {
                System.out.println("PASS 15: DeliveryService.calculate: STANDARD dist 12 -> 600.0");
                pass++;
            } else {
                System.out.println("FAIL 15: Неверная стоимость: " + cost + ", ожидалось 600.0");
            }
        } catch (Exception e) {
            System.out.println("FAIL 15: Исключение: " + e.getMessage());
        }

        // --- 16. DeliveryService.calculate: STANDARD, weight 25 -> IllegalArgumentException (R6) ---
        try {
            DeliveryRequest req = new DeliveryRequest(DeliveryType.STANDARD, 10, 25, 5000);
            service.calculate(req);
            System.out.println("FAIL 16: Ожидался IllegalArgumentException при весе 25 кг (лимит 20)");
        } catch (IllegalArgumentException e) {
            System.out.println("PASS 16: DeliveryService.calculate: перевес (25 кг > 20) -> IAE (" + e.getMessage() + ")");
            pass++;
        } catch (Exception e) {
            System.out.println("FAIL 16: Неверный тип исключения: " + e);
        }

        // --- 17. DeliveryService.calculate: PICKUP, distance 0 -> 0.0 ---
        try {
            DeliveryRequest req = new DeliveryRequest(DeliveryType.PICKUP, 0, 10, 8000);
            double cost = service.calculate(req);
            if (Math.abs(cost - 0.0) < 0.001) {
                System.out.println("PASS 17: DeliveryService.calculate: PICKUP -> 0.0");
                pass++;
            } else {
                System.out.println("FAIL 17: Неверная стоимость для PICKUP: " + cost);
            }
        } catch (Exception e) {
            System.out.println("FAIL 17: Исключение: " + e.getMessage());
        }

        // --- 18. DeliveryService.calculate: EXPRESS, distance 5, weight 1.2, order 4000 -> 1540.0 (Вариант 4) ---
        try {
            DeliveryRequest req = new DeliveryRequest(DeliveryType.EXPRESS, 5, 1.2, 4000);
            double cost = service.calculate(req);
            if (Math.abs(cost - 1540.0) < 0.001) {
                System.out.println("PASS 18: DeliveryService.calculate: EXPRESS dist 5 -> 1540.0 (база 1500)");
                pass++;
            } else {
                System.out.println("FAIL 18: Неверная стоимость: " + cost + ", ожидалось 1540.0");
            }
        } catch (Exception e) {
            System.out.println("FAIL 18: Исключение: " + e.getMessage());
        }

        // --- 19. Вариант 4 (Часть А): ExpressPolicy базовая стоимость 1500 на границе dist=15 -> 1600.0 ---
        try {
            ExpressPolicy exp = new ExpressPolicy();
            DeliveryRequest req = new DeliveryRequest(DeliveryType.EXPRESS, 15, 5.0, 10000);
            double cost = exp.calculateCost(req);
            if (Math.abs(cost - 1600.0) < 0.001) {
                System.out.println("PASS 19: Вариант 4 (Часть А): ExpressPolicy dist 15, order 10000 -> 1600.0 (max(1500, 1500) + 100)");
                pass++;
            } else {
                System.out.println("FAIL 19: Ожидалось 1600.0, получено: " + cost);
            }
        } catch (Exception e) {
            System.out.println("FAIL 19: Исключение: " + e.getMessage());
        }

        // --- 20. Вариант 4 (Часть А): ExpressPolicy dist=0, order=2000 -> 1520.0 (минимум 1500) ---
        try {
            ExpressPolicy exp = new ExpressPolicy();
            DeliveryRequest req = new DeliveryRequest(DeliveryType.EXPRESS, 0, 1.0, 2000);
            double cost = exp.calculateCost(req);
            if (Math.abs(cost - 1520.0) < 0.001) {
                System.out.println("PASS 20: Вариант 4 (Часть А): ExpressPolicy dist 0, order 2000 -> 1520.0 (база 1500 + 20)");
                pass++;
            } else {
                System.out.println("FAIL 20: Ожидалось 1520.0, получено: " + cost);
            }
        } catch (Exception e) {
            System.out.println("FAIL 20: Исключение: " + e.getMessage());
        }

        // --- 21. Вариант 4 (Часть Б): DeliveryService.addExpressOnly отбирает только поддерживаемые EXPRESS ---
        try {
            DeliveryRequest r1 = new DeliveryRequest(DeliveryType.STANDARD, 12, 4.5, 12000);
            DeliveryRequest r2 = new DeliveryRequest(DeliveryType.EXPRESS, 5, 1.2, 4000);
            DeliveryRequest r3 = new DeliveryRequest(DeliveryType.EXPRESS, 10, 15.0, 5000);
            DeliveryRequest r4 = new DeliveryRequest(DeliveryType.PICKUP, 0, 10, 8000);
            DeliveryRequest r5 = new DeliveryRequest(DeliveryType.EXPRESS, 20, 10.0, 10000);
            List<DeliveryRequest> list = Arrays.asList(r1, r2, r3, r4, r5);

            List<DeliveryRequest> expressOnly = DeliveryService.addExpressOnly(service, list);
            if (expressOnly.size() == 2 && expressOnly.contains(r2) && expressOnly.contains(r5)) {
                System.out.println("PASS 21: Вариант 4 (Часть Б): addExpressOnly отобрал 2 поддерживаемых EXPRESS-запроса из 5");
                pass++;
            } else {
                System.out.println("FAIL 21: Неверный результат addExpressOnly, size=" + expressOnly.size());
            }
        } catch (Exception e) {
            System.out.println("FAIL 21: Исключение: " + e.getMessage());
        }

        // --- 22. Вариант 4 (Часть Б): addExpressOnly на пустом списке и null -> пустой список ---
        try {
            List<DeliveryRequest> resEmpty = service.addExpressOnly(new ArrayList<>());
            List<DeliveryRequest> resNull = DeliveryService.addExpressOnly(service, null);

            if (resEmpty.isEmpty() && resNull.isEmpty()) {
                System.out.println("PASS 22: Вариант 4 (Часть Б): addExpressOnly на пустом/null списке -> пустой список");
                pass++;
            } else {
                System.out.println("FAIL 22: Ожидались пустые списки");
            }
        } catch (Exception e) {
            System.out.println("FAIL 22: Исключение: " + e.getMessage());
        }

        System.out.println("--------------------------------------------------");
        System.out.printf("Итог Unit-тестов: %d / %d PASS%n", pass, totalTests);
        System.out.println("--------------------------------------------------\n");

        runDataDrivenTests(service);
    }

    private static void runDataDrivenTests(DeliveryService service) {
        System.out.println("=== РЕЖИМ 2: Data-Driven тестирование (data/sample.csv) ===");
        String[] candidatePaths = {
            "data/sample.csv",
            "starter_project/data/sample.csv",
            "practice_10/starter_project/data/sample.csv",
            "practice_10/data/sample.csv",
            "../data/sample.csv",
            "../../data/sample.csv"
        };

        File file = null;
        for (String p : candidatePaths) {
            File f = new File(p);
            if (f.exists()) {
                file = f;
                break;
            }
        }

        if (file == null) {
            System.out.println("FAIL: Файл data/sample.csv не найден.");
            return;
        }

        int passed = 0;
        int total = 0;

        try (BufferedReader br = new BufferedReader(new FileReader(file, StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                if (line.startsWith("type;distanceKm")) {
                    continue;
                }

                total++;
                String[] parts = line.split(";");
                if (parts.length < 5) {
                    System.out.printf("FAIL data/%02d: неверный формат строки: %s%n", total, line);
                    continue;
                }

                String typeStr = parts[0].trim();
                double distanceKm = Double.parseDouble(parts[1].trim());
                double weightKg = Double.parseDouble(parts[2].trim());
                double orderAmount = Double.parseDouble(parts[3].trim());
                String expected = parts[4].trim();

                DeliveryType type = DeliveryType.valueOf(typeStr);
                DeliveryRequest req = new DeliveryRequest(type, distanceKm, weightKg, orderAmount);

                try {
                    double actualCost = service.calculate(req);
                    if (expected.startsWith("OK:cost=")) {
                        double expCost = Double.parseDouble(expected.substring("OK:cost=".length()));
                        if (Math.abs(actualCost - expCost) < 0.001) {
                            System.out.printf("PASS data/%02d: %s dist=%.1f wt=%.1f ord=%.0f -> cost=%.1f (ожидалось: %s)%n",
                                    total, type, distanceKm, weightKg, orderAmount, actualCost, expected);
                            passed++;
                        } else {
                            System.out.printf("FAIL data/%02d: %s -> cost=%.1f (ожидалось: %s)%n",
                                    total, type, actualCost, expected);
                        }
                    } else {
                        System.out.printf("FAIL data/%02d: ожидался пропуск (%s), но получен успешный расчёт cost=%.1f%n",
                                total, expected, actualCost);
                    }
                } catch (IllegalArgumentException e) {
                    if (expected.startsWith("SKIP:")) {
                        System.out.printf("PASS data/%02d: Ожидаемый пропуск %s wt=%.1f: %s (ожидалось: %s)%n",
                                total, type, weightKg, e.getMessage(), expected);
                        passed++;
                    } else {
                        System.out.printf("FAIL data/%02d: Неожиданное исключение: %s (ожидалось: %s)%n",
                                total, e.getMessage(), expected);
                    }
                } catch (Exception e) {
                    System.out.printf("FAIL data/%02d: Непредвиденная ошибка (%s): %s%n",
                            total, e.getClass().getSimpleName(), e.getMessage());
                }
            }
        } catch (Exception e) {
            System.out.println("Ошибка при чтении sample.csv: " + e.getMessage());
        }

        System.out.println("--------------------------------------------------");
        System.out.printf("Итог Data-Driven: %d / %d PASS%n", passed, total);
        System.out.println("--------------------------------------------------\n");
    }

    private static void runInteractiveMode() {
        DeliveryPolicyFactory factory = new DeliveryPolicyFactory();
        DeliveryService service = new DeliveryService(factory);
        Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8);

        System.out.println("==================================================");
        System.out.println("   ИНТЕРАКТИВНЫЙ РЕЖИМ РАСЧЁТА СТОИМОСТИ ДОСТАВКИ");
        System.out.println("   Вариант 4 (ЭФБО-12-25, Аниканов Никита)");
        System.out.println("   Формат ввода: <TYPE> <distanceKm> <weightKg> <orderAmount>");
        System.out.println("   Пример: STANDARD 12 4.5 12000");
        System.out.println("   Для выхода введите 'exit' или пустую строку");
        System.out.println("==================================================");

        while (true) {
            System.out.print("\nВведите параметры доставки > ");
            if (!scanner.hasNextLine()) {
                break;
            }
            String line = scanner.nextLine().trim();
            if (line.isEmpty() || "exit".equalsIgnoreCase(line) || "quit".equalsIgnoreCase(line)) {
                System.out.println("Завершение интерактивного режима.");
                break;
            }

            String[] parts = line.split("\\s+");
            if (parts.length < 4) {
                System.out.println("Ошибка: требуется 4 параметра (<TYPE> <distanceKm> <weightKg> <orderAmount>)");
                continue;
            }

            try {
                DeliveryType type = DeliveryType.valueOf(parts[0].toUpperCase());
                double distance = Double.parseDouble(parts[1]);
                double weight = Double.parseDouble(parts[2]);
                double order = Double.parseDouble(parts[3]);

                DeliveryRequest req = new DeliveryRequest(type, distance, weight, order);
                double cost = service.calculate(req);
                System.out.printf("=> Результат расчёта: %.2f руб. (способ: %s)%n", cost, type);
            } catch (IllegalArgumentException e) {
                System.out.println("=> Доставка не поддерживается / ошибка: " + e.getMessage());
            } catch (Exception e) {
                System.out.println("=> Некорректный ввод: " + e.getMessage());
            }
        }
    }
}
