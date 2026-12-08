package ru.edu.pr07;

/**
 * Стратегия экспресс-доставки.
 * Правило R7 (с учётом Варианта 4, Часть А):
 * - Поддерживает только тип EXPRESS и вес не более 10 кг (weightKg <= 10).
 * - Формула расчёта стоимости: max(1500, distanceKm * 100) + orderAmount * 0.01.
 */
public class ExpressPolicy implements DeliveryPolicy {

    private static final double BASE_COST = 1500.0;

    @Override
    public boolean supports(DeliveryRequest r) {
        if (r == null) {
            return false;
        }
        return r.type() == DeliveryType.EXPRESS && r.weightKg() <= 10.0 && r.weightKg() >= 0 && r.distanceKm() >= 0;
    }

    @Override
    public double calculateCost(DeliveryRequest r) {
        if (!supports(r)) {
            throw new IllegalArgumentException("Запрос не поддерживается экспресс-доставкой");
        }
        // Вариант 4 (Часть А): базовая стоимость экспресс-доставки повышена до 1500 (вместо 1000)
        return Math.max(BASE_COST, r.distanceKm() * 100.0) + (r.orderAmount() * 0.01);
    }
}
