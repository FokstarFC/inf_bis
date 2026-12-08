package ru.edu.pr07;

/**
 * Стратегия самовывоза.
 * Правило R5:
 * - Всегда поддерживает запрос (supports = true).
 * - Стоимость самовывоза всегда равна 0 (самовывоз бесплатный).
 */
public class PickupPolicy implements DeliveryPolicy {

    @Override
    public boolean supports(DeliveryRequest r) {
        // R5: PickupPolicy всегда поддерживает запрос
        return r != null && (r.type() == null || r.type() == DeliveryType.PICKUP);
    }

    @Override
    public double calculateCost(DeliveryRequest r) {
        // R5: Стоимость самовывоза всегда 0
        return 0.0;
    }
}
