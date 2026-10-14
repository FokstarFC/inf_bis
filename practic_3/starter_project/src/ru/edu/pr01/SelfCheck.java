package ru.edu.pr01;

public class SelfCheck {
    public static void main(String[] args) {
        boolean ok = true;

        try {
            // 1. Базовый тест преподавателя (2 * 100 - 10% + 20% НДС = 216.0)
            ok &= (OrderCalculator.calculateBase(2, 100.0) == 200.0);
            ok &= (Math.abs(OrderCalculator.calculateTotal(2, 100.0, 10.0, 20.0) - 216.0) < 0.001);

            // 2. Валидация минимума
            ok &= OrderCalculator.isValid(1, 0.01, 0.0);

            // 3. Валидация максимума
            ok &= OrderCalculator.isValid(10000, 5000000.0, 30.0);

            // 4. Ошибка: количество = 0
            ok &= !OrderCalculator.isValid(0, 100.0, 10.0);

            // 5. Ошибка: количество = 10001
            ok &= !OrderCalculator.isValid(10001, 100.0, 10.0);

            // 6. Ошибка: цена > 5 000 000
            ok &= !OrderCalculator.isValid(10, 5000000.01, 10.0);

            // 7. Ошибка: скидка > 30%
            ok &= !OrderCalculator.isValid(10, 100.0, 30.1);

            // 8. Проверка Варианта 3 (< 50 000 руб. 15%)
            ok &= (OrderCalculator.determineDiscountPercent(10000.0, 10.0) == 15.0);

            // 9. Проверка Варианта 3 (50 000 - 100 000 руб. 20%)
            ok &= (OrderCalculator.determineDiscountPercent(60000.0, 10.0) == 20.0);

            // 10. Проверка Варианта 3 (> 100 000 руб. 25%)
            ok &= (OrderCalculator.determineDiscountPercent(200000.0, 10.0) == 25.0);

        } catch (Exception e) {
            System.out.println("FAIL exception " + e.getMessage());
            ok = false;
        }

        System.out.println(ok ? "PASS" : "FAIL  complete TODO methods");
    }
}