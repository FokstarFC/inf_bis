package ru.edu.pr03;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.Scanner;

public class SelfCheck {

    public static void main(String[] args) {
        System.out.println("РЕЖИМ 1: Unit-проверки (в коде)");
        int passCount = 0;
        int totalTests = 17;
        ApprovalRouter router = new ApprovalRouter();

        try {
            if (router.route(10000, true, RiskLevel.LOW, true) == ApprovalRoute.SECURITY_REVIEW) passCount++;
            else System.out.println("FAIL: Unit 1");
        } catch (Exception e) { System.out.println("FAIL: Unit 1 exception"); }

        try {
            if (router.route(10000, true, RiskLevel.HIGH, false) == ApprovalRoute.DIRECTOR_REVIEW) passCount++;
            else System.out.println("FAIL: Unit 2");
        } catch (Exception e) { System.out.println("FAIL: Unit 2 exception"); }

        try {
            if (router.route(10000, false, RiskLevel.HIGH, true) == ApprovalRoute.SECURITY_REVIEW) passCount++;
            else System.out.println("FAIL: Unit 3");
        } catch (Exception e) { System.out.println("FAIL: Unit 3 exception"); }

        try {
            if (router.route(600000, true, RiskLevel.LOW, false) == ApprovalRoute.FINANCE_REVIEW) passCount++;
            else System.out.println("FAIL: Unit 4");
        } catch (Exception e) { System.out.println("FAIL: Unit 4 exception"); }

        try {
            if (router.route(10000, true, RiskLevel.LOW, false) == ApprovalRoute.FAST_TRACK) passCount++;
            else System.out.println("FAIL: Unit 5");
        } catch (Exception e) { System.out.println("FAIL: Unit 5 exception"); }

        try {
            if (router.route(500000, false, RiskLevel.LOW, false) == ApprovalRoute.FINANCE_REVIEW) passCount++;
            else System.out.println("FAIL: Unit 6");
        } catch (Exception e) { System.out.println("FAIL: Unit 6 exception"); }

        try {
            if (router.route(10000, false, RiskLevel.LOW, false) == ApprovalRoute.STANDARD) passCount++;
            else System.out.println("FAIL: Unit 7");
        } catch (Exception e) { System.out.println("FAIL: Unit 7 exception"); }

        try {
            if (router.route(60000, false, RiskLevel.MEDIUM, false) == ApprovalRoute.FINANCE_REVIEW) passCount++;
            else System.out.println("FAIL: Unit 8");
        } catch (Exception e) { System.out.println("FAIL: Unit 8 exception"); }


        try {
            if (router.route(10000, false, RiskLevel.LOW, true) == ApprovalRoute.SECURITY_REVIEW) passCount++;
            else System.out.println("FAIL: Unit 9");
        } catch (Exception e) { System.out.println("FAIL: Unit 9 exception"); }

        try {
            if (router.route(499999, true, RiskLevel.LOW, false) == ApprovalRoute.FAST_TRACK) passCount++;
            else System.out.println("FAIL: Unit 10");
        } catch (Exception e) { System.out.println("FAIL: Unit 10 exception"); }

        try {
            if (router.route(500001, false, RiskLevel.LOW, false) == ApprovalRoute.FINANCE_REVIEW) passCount++;
            else System.out.println("FAIL: Unit 11");
        } catch (Exception e) { System.out.println("FAIL: Unit 11 exception"); }

        try {
            router.route(-1, true, RiskLevel.LOW, false);
            System.out.println("FAIL: Unit 12 (ожидалось исключение)");
        } catch (IllegalArgumentException e) { passCount++; }

        try {
            router.route(10000, true, null, false);
            System.out.println("FAIL: Unit 13 (ожидалось исключение)");
        } catch (IllegalArgumentException e) { passCount++; }

        try {
            if (router.route(60000, false, RiskLevel.LOW, false) == ApprovalRoute.FINANCE_REVIEW) passCount++;
            else System.out.println("FAIL: Unit 14");
        } catch (Exception e) { System.out.println("FAIL: Unit 14 exception"); }

        try {
            if (router.route(10000, false, RiskLevel.MEDIUM, false) == ApprovalRoute.DIRECTOR_REVIEW) passCount++;
            else System.out.println("FAIL: Unit 15");
        } catch (Exception e) { System.out.println("FAIL: Unit 15 exception"); }

        try {
            if (router.addStandardEligibility(10000, false, RiskLevel.LOW, false)) passCount++;
            else System.out.println("FAIL: Unit 16");
        } catch (Exception e) { System.out.println("FAIL: Unit 16 exception"); }

        try {
            if (!router.addStandardEligibility(10000, true, RiskLevel.LOW, false)) passCount++;
            else System.out.println("FAIL: Unit 17");
        } catch (Exception e) { System.out.println("FAIL: Unit 17 exception"); }

        System.out.println("Unit-tests passed: " + passCount + "/" + totalTests);

        System.out.println("\nРЕЖИМ 2: Data-Driven тестирование (sample.csv)");
        runDataDrivenTests(router);

        if (args.length > 0 && "--interactive".equals(args[0])) {
            System.out.println("\nРЕЖИМ 3: Интерактивный режим");
            runInteractiveMode(router);
        }
    }

    private static void runDataDrivenTests(ApprovalRouter router) {
        try {
            List<String> lines = Files.readAllLines(Paths.get("data/sample.csv"));
            int passed = 0;
            int total = 0;

            for (int i = 0; i < lines.size(); i++) {
                String line = lines.get(i).trim();
                if (line.isEmpty() || line.startsWith("#") || i == 0) continue;

                String[] parts = line.split(";", -1);
                if (parts.length < 5) continue;

                total++;
                String rawAmount = parts[0].trim();
                String rawUrgent = parts[1].trim();
                String rawRisk = parts[2].trim();
                String rawPersonal = parts[3].trim();   
                String expected = parts[4].trim();

                try {
                    long amount = Long.parseLong(rawAmount);
                    boolean urgent = Boolean.parseBoolean(rawUrgent);
                    RiskLevel risk = "null".equalsIgnoreCase(rawRisk) ? null : RiskLevel.valueOf(rawRisk);
                    boolean personal = Boolean.parseBoolean(rawPersonal);

                    ApprovalRoute result = router.route(amount, urgent, risk, personal);
                    if (result.name().equals(expected)) {
                        System.out.printf("PASS data/%d: %s -> %s%n", total, line, result);
                        passed++;
                    } else {
                        System.out.printf("FAIL data/%d: Ожидалось %s, получено %s%n", total, expected, result);
                    }
                } catch (Exception e) {
                    if ("ERROR".equals(expected)) {
                        System.out.printf("PASS data/%d: Корректно отловлена ошибка: %s%n", total, e.getMessage());
                        passed++;
                    } else {
                        System.out.printf("FAIL data/%d: Неожиданная ошибка %s%n", total, e.getMessage());
                    }
                }
            }
            System.out.println("Data-driven: " + passed + "/" + total + " passed.");
        } catch (Exception e) {
            System.out.println("Ошибка при чтении data/sample.csv: " + e.getMessage());
        }
    }

    private static void runInteractiveMode(ApprovalRouter router) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Введите заявку в формате: amount;urgent;risk;personal (например, 10000;true;LOW;false):");
        System.out.print("> ");

        while (scanner.hasNextLine()) {
            String line = scanner.nextLine().trim();
            if ("exit".equalsIgnoreCase(line) || line.isEmpty()) break;

            String[] parts = line.split(";", -1);
            if (parts.length != 4) {
                System.out.println("Ошибка: ожидалось 4 параметра через точку с запятой!");
                System.out.print("> ");
                continue;
            }

            try {
                long amount = Long.parseLong(parts[0].trim());
                boolean urgent = Boolean.parseBoolean(parts[1].trim());
                RiskLevel risk = RiskLevel.valueOf(parts[2].trim());
                boolean personal = Boolean.parseBoolean(parts[3].trim());

                ApprovalRoute route = router.route(amount, urgent, risk, personal);
                boolean isEligible = router.addStandardEligibility(amount, urgent, risk, personal);

                System.out.println("----------------------------------------");
                System.out.println("Маршрут согласования: " + route);
                System.out.println("Подходит под STANDARD (В4): " + isEligible);
                System.out.println("----------------------------------------");
            } catch (Exception e) {
                System.out.println("Ошибка: " + e.getMessage());
                System.out.println("----------------------------------------");
            }
            System.out.print("> ");
        }
    }
}