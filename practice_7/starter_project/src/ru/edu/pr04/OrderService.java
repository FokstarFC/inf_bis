package ru.edu.pr04;

/**
 * Сервисный класс (Service Layer) для управления заказами.
 * Предоставляет фабричный метод для создания новых заказов в статусе DRAFT.
 */
public class OrderService {

    /**
     * Создаёт новый заказ для указанного сотрудника.
     */
    public Order createOrder(Employee employee) {
        return new Order(employee);
    }
}
