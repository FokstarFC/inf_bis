package ru.edu.pr01;

public class SelfCheck {
    public static void main(String[] args) {
        int pass = 0;
        int total = 11;

        System.out.println("=== РЕЖИМ 1: Unit-проверки (OrderCalculator) ===");
        try {
            if (OrderCalculator.calculateBase(2, 100.0) == 200.0) {
                System.out.println("PASS 01: calculateBase: 2 * 100.0 = 200.0");
                pass++;
            } else {
                System.out.println("FAIL 01: calculateBase вернул неверный результат");
            }

            if (Math.abs(OrderCalculator.calculateTotal(2, 100.0, 10.0, 20.0) - 216.0) < 0.001) {
                System.out.println("PASS 02: calculateTotal: 2 * 100 - 10% + 20% НДС = 216.0");
                pass++;
            } else {
                System.out.println("FAIL 02: calculateTotal вернул неверный результат");
            }

            if (OrderCalculator.isValid(1, 0.01, 0.0)) {
                System.out.println("PASS 03: isValid: нижняя граница (1, 0.01, 0.0) -> true");
                pass++;
            } else {
                System.out.println("FAIL 03: isValid отклонил нижнюю границу");
            }

            if (OrderCalculator.isValid(10000, 5000000.0, 30.0)) {
                System.out.println("PASS 04: isValid: верхняя граница (10000, 5000000.0, 30.0) -> true");
                pass++;
            } else {
                System.out.println("FAIL 04: isValid отклонил верхнюю границу");
            }

            if (!OrderCalculator.isValid(0, 100.0, 10.0)) {
                System.out.println("PASS 05: isValid: количество = 0 -> отклонено (false)");
                pass++;
            } else {
                System.out.println("FAIL 05: isValid пропустил количество = 0");
            }

            if (!OrderCalculator.isValid(10001, 100.0, 10.0)) {
                System.out.println("PASS 06: isValid: количество = 10001 -> отклонено (false)");
                pass++;
            } else {
                System.out.println("FAIL 06: isValid пропустил количество = 10001");
            }

            if (!OrderCalculator.isValid(10, 5000000.01, 10.0)) {
                System.out.println("PASS 07: isValid: цена > 5 000 000 -> отклонено (false)");
                pass++;
            } else {
                System.out.println("FAIL 07: isValid пропустил цену выше лимита");
            }

            if (!OrderCalculator.isValid(10, 100.0, 30.1)) {
                System.out.println("PASS 08: isValid: скидка > 30% -> отклонено (false)");
                pass++;
            } else {
                System.out.println("FAIL 08: isValid пропустил скидку выше 30%");
            }

            if (OrderCalculator.determineDiscountPercent(10000.0, 10.0) == 15.0) {
                System.out.println("PASS 09: determineDiscountPercent: сумма < 50k -> 15.0%");
                pass++;
            } else {
                System.out.println("FAIL 09: determineDiscountPercent неверно определил 15%");
            }

            if (OrderCalculator.determineDiscountPercent(60000.0, 10.0) == 20.0) {
                System.out.println("PASS 10: determineDiscountPercent: сумма 50k..100k -> 20.0%");
                pass++;
            } else {
                System.out.println("FAIL 10: determineDiscountPercent неверно определил 20%");
            }

            if (OrderCalculator.determineDiscountPercent(200000.0, 10.0) == 25.0) {
                System.out.println("PASS 11: determineDiscountPercent: сумма > 100k -> 25.0%");
                pass++;
            } else {
                System.out.println("FAIL 11: determineDiscountPercent неверно определил 25%");
            }
        } catch (Exception e) {
            System.out.println("FAIL exception: " + e.getMessage());
        }

        System.out.println("--------------------------------------------------");
        System.out.println("Итог Unit-тестирования: " + pass + " / " + total + " PASS");
        System.out.println("--------------------------------------------------");
        System.out.println(pass == total ? "PASS" : "FAIL  complete TODO methods");
    }
}
