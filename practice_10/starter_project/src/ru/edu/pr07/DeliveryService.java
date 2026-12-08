package ru.edu.pr07;

import java.util.ArrayList;
import java.util.List;

/**
 * Сервис расчёта стоимости доставки.
 * Правило R8:
 * - Использует DeliveryPolicyFactory для получения стратегии.
 * - Вызывает supports() и calculateCost() полиморфно – без if-else по типам.
 * Правило R3:
 * - Невозможность доставки выражается через supports() == false -> IllegalArgumentException.
 */
public class DeliveryService {

    private final DeliveryPolicyFactory factory;

    public DeliveryService(DeliveryPolicyFactory factory) {
        if (factory == null) {
            throw new IllegalArgumentException("Фабрика политик не может быть null");
        }
        this.factory = factory;
    }

    /**
     * Полиморфный расчёт стоимости доставки для одного запроса.
     */
    public double calculate(DeliveryRequest r) {
        if (r == null || r.type() == null) {
            throw new IllegalArgumentException("Запрос доставки и тип не могут быть null");
        }
        DeliveryPolicy policy = factory.get(r.type());

        if (!policy.supports(r)) {
            throw new IllegalArgumentException("Unsupported delivery");
        }

        return policy.calculateCost(r);
    }

    /**
     * Вариант 4 (Часть Б): Фильтрация списка запросов — возвращаются только запросы,
     * которые поддерживаются экспресс-доставкой (ExpressPolicy.supports == true).
     * Реализовано простым циклом без Stream API.
     */
    public List<DeliveryRequest> addExpressOnly(List<DeliveryRequest> requests) {
        List<DeliveryRequest> result = new ArrayList<>();
        if (requests == null) {
            return result;
        }
        DeliveryPolicy expressPolicy = factory.get(DeliveryType.EXPRESS);
        for (DeliveryRequest req : requests) {
            if (req != null && expressPolicy.supports(req)) {
                result.add(req);
            }
        }
        return result;
    }

    /**
     * Вариант 4 (Часть Б): Статический метод делегирования по сигнатуре задания
     * addExpressOnly(DeliveryService, List<DeliveryRequest>) -> List<DeliveryRequest>.
     */
    public static List<DeliveryRequest> addExpressOnly(DeliveryService service, List<DeliveryRequest> requests) {
        if (service == null) {
            throw new IllegalArgumentException("DeliveryService не может быть null");
        }
        return service.addExpressOnly(requests);
    }
}
