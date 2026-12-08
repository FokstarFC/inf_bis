package ru.edu.pr07;

/**
 * Фабрика для выбора политики доставки по её типу.
 * Правило R4:
 * - Отвечает исключительно за создание/выбор подходящей реализации DeliveryPolicy.
 * - Не содержит формул расчёта стоимости (Single Responsibility Principle).
 * Правило R9:
 * - Добавление нового типа доставки требует лишь новой ветки в фабрике,
 *   не затрагивая существующие политики и сервис доставки.
 */
public class DeliveryPolicyFactory {

    public DeliveryPolicy get(DeliveryType type) {
        if (type == null) {
            throw new IllegalArgumentException("Тип доставки не может быть null");
        }
        switch (type) {
            case STANDARD:
                return new StandardCourierPolicy();
            case EXPRESS:
                return new ExpressPolicy();
            case PICKUP:
                return new PickupPolicy();
            default:
                throw new IllegalArgumentException("Неизвестный тип доставки: " + type);
        }
    }
}
