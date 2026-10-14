package ru.edu.pr02;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

public class SelfCheck {

    public static void main(String[] args) {
        System.out.println("РЕЖИМ 1: Unit-проверки (в коде)");
        int passCount = 0;
        int totalUnitTests = 23;

        // 1. parseHours - корректная
        try {
            int[] res = TimesheetAnalyzer.parseHours("8;9;10;8;8");
            if (Arrays.equals(res, new int[]{8, 9, 10, 8, 8})) { passCount++; System.out.println("PASS: parseHours valid"); }
            else { System.out.println("FAIL: parseHours valid"); }
        } catch (Exception e) { System.out.println("FAIL: parseHours valid: " + e.getMessage()); }

        // 2. parseHours - пустая строка
        try {
            TimesheetAnalyzer.parseHours("");
            System.out.println("FAIL: parseHours empty");
        } catch (IllegalArgumentException e) { passCount++; System.out.println("PASS: parseHours empty"); }

        // 3. parseHours - значение 17
        try {
            TimesheetAnalyzer.parseHours("8;8;17;8;8");
            System.out.println("FAIL: parseHours range 17");
        } catch (IllegalArgumentException e) { passCount++; System.out.println("PASS: parseHours range 17"); }

        // 4. parseHours - не-число
        try {
            TimesheetAnalyzer.parseHours("8;abc;8;8;8");
            System.out.println("FAIL: parseHours non-number");
        } catch (IllegalArgumentException e) { passCount++; System.out.println("PASS: parseHours non-number"); }

        // 5. parseHours - 4 значения
        try {
            TimesheetAnalyzer.parseHours("8;8;8;8");
            System.out.println("FAIL: parseHours 4 values");
        } catch (IllegalArgumentException e) { passCount++; System.out.println("PASS: parseHours 4 values"); }

        // 6. parseHours - trailing;
        try {
            TimesheetAnalyzer.parseHours("8;8;8;8;8;");
            System.out.println("FAIL: parseHours trailing semicolon");
        } catch (IllegalArgumentException e) { passCount++; System.out.println("PASS: parseHours trailing semicolon"); }

        // 7. parseHours - ведущий ноль
        try {
            TimesheetAnalyzer.parseHours("08;8;8;8;8");
            System.out.println("FAIL: parseHours leading zero");
        } catch (IllegalArgumentException e) { passCount++; System.out.println("PASS: parseHours leading zero"); }

        // 8. total - типовое
        if (TimesheetAnalyzer.total(new int[]{8, 9, 10, 8, 8}) == 43) { passCount++; System.out.println("PASS: total typical"); }
        else { System.out.println("FAIL: total typical"); }

        // 9. total - нижняя граница
        if (TimesheetAnalyzer.total(new int[]{0, 0, 0, 0, 0}) == 0) { passCount++; System.out.println("PASS: total zeros"); }
        else { System.out.println("FAIL: total zeros"); }

        // 10. total - верхняя граница
        if (TimesheetAnalyzer.total(new int[]{16, 16, 16, 16, 16}) == 80) { passCount++; System.out.println("PASS: total max"); }
        else { System.out.println("FAIL: total max"); }

        // 11. average - типовое
        if (Math.abs(TimesheetAnalyzer.average(new int[]{8, 9, 10, 8, 8}) - 8.6) < 0.001) { passCount++; System.out.println("PASS: average typical"); }
        else { System.out.println("FAIL: average typical"); }

        // 12. average - целое
        if (Math.abs(TimesheetAnalyzer.average(new int[]{8, 8, 8, 8, 8}) - 8.0) < 0.001) { passCount++; System.out.println("PASS: average integer"); }
        else { System.out.println("FAIL: average integer"); }

        // 13. average - дробное
        if (Math.abs(TimesheetAnalyzer.average(new int[]{7, 8, 9, 8, 7}) - 7.8) < 0.001) { passCount++; System.out.println("PASS: average fractional"); }
        else { System.out.println("FAIL: average fractional"); }

        // 14. overtimeDays - нет переработки
        if (TimesheetAnalyzer.overtimeDays(new int[]{8, 8, 8, 8, 8}) == 0) { passCount++; System.out.println("PASS: overtimeDays zero"); }
        else { System.out.println("FAIL: overtimeDays zero"); }

        // 15. overtimeDays - два дня
        if (TimesheetAnalyzer.overtimeDays(new int[]{9, 8, 7, 10, 8}) == 2) { passCount++; System.out.println("PASS: overtimeDays 2 days"); }
        else { System.out.println("FAIL: overtimeDays 2 days"); }

        // 16. overtimeDays - граница 8
        if (TimesheetAnalyzer.overtimeDays(new int[]{8, 9, 8, 8, 8}) == 1) { passCount++; System.out.println("PASS: overtimeDays boundary 8"); }
        else { System.out.println("FAIL: overtimeDays boundary 8"); }

        // 17. weeklyOvertime - сумма 40
        if (TimesheetAnalyzer.weeklyOvertime(new int[]{8, 8, 8, 8, 8}) == 0) { passCount++; System.out.println("PASS: weeklyOvertime sum 40"); }
        else { System.out.println("FAIL: weeklyOvertime sum 40"); }

        // 18. weeklyOvertime - сумма 50
        if (TimesheetAnalyzer.weeklyOvertime(new int[]{10, 10, 10, 10, 10}) == 10) { passCount++; System.out.println("PASS: weeklyOvertime sum 50"); }
        else { System.out.println("FAIL: weeklyOvertime sum 50"); }

        // 19. weeklyOvertime - сумма < 40
        if (TimesheetAnalyzer.weeklyOvertime(new int[]{6, 6, 6, 6, 6}) == 0) { passCount++; System.out.println("PASS: weeklyOvertime sum < 40"); }
        else { System.out.println("FAIL: weeklyOvertime sum < 40"); }

        // --- ПРОВЕРКИ ВАРИАНТА 4 ---
        // 20. Часть А: total игнорирует 0 (выходные)
        if (TimesheetAnalyzer.total(new int[]{8, 0, 8, 0, 8}) == 24) { passCount++; System.out.println("PASS: Variant 4 Part A (total ignores 0)"); }
        else { System.out.println("FAIL: Variant 4 Part A"); }

        // 21. Часть А: total при всех 0 даёт 0
        if (TimesheetAnalyzer.total(new int[]{0, 0, 0, 0, 0}) == 0) { passCount++; System.out.println("PASS: Variant 4 Part A (all zeros)"); }
        else { System.out.println("FAIL: Variant 4 Part A (all zeros)"); }

        // 22. Часть Б: addWorkingDaysCount считает дни > 0
        if (TimesheetAnalyzer.addWorkingDaysCount(new int[]{8, 0, 9, 0, 7}) == 3) { passCount++; System.out.println("PASS: Variant 4 Part B (3 working days)"); }
        else { System.out.println("FAIL: Variant 4 Part B"); }

        // 23. Часть Б: addWorkingDaysCount при всех 0 даёт 0
        if (TimesheetAnalyzer.addWorkingDaysCount(new int[]{0, 0, 0, 0, 0}) == 0) { passCount++; System.out.println("PASS: Variant 4 Part B (0 working days)"); }
        else { System.out.println("FAIL: Variant 4 Part B (0 working days)"); }

        System.out.println("Unit-tests passed: " + passCount + "/" + totalUnitTests);

        System.out.println("\nРЕЖИМ 2: Data-Driven тестирование (sample.csv)");
        runDataDrivenTests();

        if (args.length > 0 && "--interactive".equals(args[0])) {
            System.out.println("\nРЕЖИМ 3: Интерактивный режим");
            runInteractiveMode();
        }
    }

    private static void runDataDrivenTests() {
        try {
            List<String> lines = Files.readAllLines(Paths.get("data/sample.csv"));
            int passed = 0;
            int total = 0;

            for (int i = 0; i < lines.size(); i++) {
                String line = lines.get(i).trim();
                

                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }

                String[] parts = line.split("\\|", -1);
                
                if (parts.length < 2) {
                    continue;
                }

                total++;
                String input = parts[0].trim();
                String expected = parts[1].trim();
                String comment = parts.length > 2 ? parts[2].trim() : "";

                if ("EMPTY".equals(input)) {
                    input = "";
                }

                try {
                    int[] hours = TimesheetAnalyzer.parseHours(input);
                    if (expected.startsWith("OK")) {
                        int sum = TimesheetAnalyzer.total(hours);
                        double avg = TimesheetAnalyzer.average(hours);
                        int od = TimesheetAnalyzer.overtimeDays(hours);
                        int wo = TimesheetAnalyzer.weeklyOvertime(hours);
                        int wd = TimesheetAnalyzer.addWorkingDaysCount(hours);

                        System.out.printf("PASS data/%d: %s -> sum=%d, avg=%.2f, od=%d, wo=%d, wd=%d (%s)%n",
                                total, input, sum, avg, od, wo, wd, comment);
                        passed++;
                    } else {
                        System.out.printf("FAIL data/%d: ожидалась ошибка, но получен успех (%s)%n", total, comment);
                    }
                } catch (IllegalArgumentException e) {
                    if (expected.startsWith("ERROR")) {
                        System.out.printf("PASS data/%d: корректно отловлена ошибка: %s (%s)%n", total, e.getMessage(), comment);
                        passed++;
                    } else {
                        System.out.printf("FAIL data/%d: неожиданная ошибка %s (%s)%n", total, e.getMessage(), comment);
                    }
                }
            }
            System.out.println("Data-driven: " + passed + "/" + total + " passed.");
        } catch (Exception e) {
            System.out.println("Ошибка при чтении data/sample.csv: " + e.getMessage());
        }
    }

    private static void runInteractiveMode() {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Введите строку табеля (или 'exit' для выхода):");
        while (scanner.hasNextLine()) {
            String line = scanner.nextLine();
            if ("exit".equalsIgnoreCase(line) || line.trim().isEmpty()) break;

            try {
                int[] hours = TimesheetAnalyzer.parseHours(line);
                System.out.println("Сумма отработанных часов: " + TimesheetAnalyzer.total(hours));
                System.out.printf("Среднее за день:          %.2f%n", TimesheetAnalyzer.average(hours));
                System.out.println("Дней с переработкой:      " + TimesheetAnalyzer.overtimeDays(hours));
                System.out.println("Недельная переработка:    " + TimesheetAnalyzer.weeklyOvertime(hours));
                System.out.println("Отработанных дней (V4):   " + TimesheetAnalyzer.addWorkingDaysCount(hours));
            } catch (Exception e) {
                System.out.println(e.getMessage());
            }
            System.out.println("---");
        }
    }
}