package ru.edu.pr04;

/**
 * Неизменяемая запись (record) сотрудника, оформляющего заказ.
 * Автоматически генерирует конструктор, геттеры (id(), fullName()),
 * а также методы equals(), hashCode() и toString().
 */
public record Employee(String id, String fullName) {

    /**
     * Компактный канонический конструктор для проверки инвариантов (Fail-Fast).
     * Запрещает создание объекта с null или пустыми полями.
     */
    public Employee {
        if (id == null || id.isBlank() || fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException("Employee data cannot be null or blank");
        }
    }
}
