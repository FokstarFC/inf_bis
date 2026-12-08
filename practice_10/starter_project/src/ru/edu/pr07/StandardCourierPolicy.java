package ru.edu.pr07;

/**
 * Стратегия расчёта стоимости доставки стандартным курьером.
 * Базовое правило R6:
 * - Поддерживает только тип STANDARD и вес не более 20 кг (weightKg <= 20).
 * - Формула расчёта стоимости: max(500, distanceKm * 50).
 */
public class StandardCourierPolicy implements DeliveryPolicy {

    @Override
    public boolean supports(DeliveryRequest r) {
        if (r == null) {
            return false;
        }
        return r.type() == DeliveryType.STANDARD && r.weightKg() <= 20.0 && r.weightKg() >= 0 && r.distanceKm() >= 0;
    }

    @Override
    public double calculateCost(DeliveryRequest r) {
        if (!supports(r)) {
            throw new IllegalArgumentException("Запрос не поддерживается курьерской доставкой");
        }
        return Math.max(500.0, r.distanceKm() * 50.0);
    }
}
