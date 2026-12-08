package ru.edu.pr04;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;

/**
 * Корень агрегата (Aggregate Root) «Заказ оборудования».
 * Класс полностью инкапсулирует коллекцию позиций items и статус заказа,
 * обеспечивая соблюдение всех бизнес-правил и целостность агрегата.
 */
public class Order {
    private final Employee employee;                 // Сотрудник, сформировавший заказ
    private final List<OrderItem> items = new ArrayList<>(); // Внутренняя коллекция позиций заказа
    private OrderStatus status = OrderStatus.DRAFT;  // Текущий статус заказа (по умолчанию DRAFT)

    /**
     * Конструктор заказа с привязкой к сотруднику.
     */
    public Order(Employee employee) {
        this.employee = Objects.requireNonNull(employee, "Employee cannot be null");
    }

    /**
     * Добавление позиции товара в заказ.
     * 
     * Правила:
     * 1. Запрещено добавлять товары в уже подтверждённый заказ (CONFIRMED).
     * 2. Товар не может быть null.
     * 3. Вариант 4 (Часть А): Запрет объединения дубликатов!
     *    Если товар с данным id уже присутствует в заказе, выбрасывается IllegalStateException.
     */
    public void addProduct(Product product, int quantity) {
        // Контроль статуса: добавление возможно только в статусе DRAFT
        if (status == OrderStatus.CONFIRMED) {
            throw new IllegalStateException("Cannot add product to CONFIRMED order");
        }
        if (product == null) {
            throw new IllegalArgumentException("Product cannot be null");
        }

        // Проверка Варианта 4: поиск дубликатов по артикулу товара
        for (OrderItem item : items) {
            if (item.getProduct().getId().equals(product.getId())) {
                throw new IllegalStateException("Duplicate product addition is forbidden (Variant 4): " + product.getId());
            }
        }

        // Добавление новой позиции в заказ
        items.add(new OrderItem(product, quantity));
    }

    /**
     * Удаление позиции товара из заказа по артикулу (productId).
     * Вариант 4 (Часть А): операция разрешена даже после подтверждения заказа (CONFIRMED).
     */
    public void removeProduct(String productId) {
        if (productId == null) {
            throw new IllegalArgumentException("productId cannot be null");
        }
        Iterator<OrderItem> iterator = items.iterator();
        while (iterator.hasNext()) {    
            if (iterator.next().getProduct().getId().equals(productId)) {
                iterator.remove();
                break;
            }
        }
    }

    /**
     * Расчёт полной стоимости заказа путем суммирования стоимости всех позиций.
     */
    public double total() {
        double sum = 0.0;
        for (OrderItem item : items) {
            sum += item.getLineTotal();
        }
        return sum;
    }

    /**
     * Подтверждение заказа (переход DRAFT -> CONFIRMED).
     * 
     * Правила:
     * 1. Нельзя подтвердить уже подтверждённый заказ.
     * 2. Нельзя подтвердить пустой заказ (items не должен быть пуст).
     */
    public void confirm() {
        if (status == OrderStatus.CONFIRMED) {
            throw new IllegalStateException("Order is already CONFIRMED");
        }
        if (items.isEmpty()) {
            throw new IllegalStateException("Cannot confirm empty order");
        }
        this.status = OrderStatus.CONFIRMED;
    }

    /**
     * Вариант 4 (Часть Б):
     * Возвращает количество уникальных позиций товаров в заказе.
     */
    public int addPositionCount() {
        return items.size();
    }

    // Геттеры
    public Employee getEmployee() { return employee; }

    /**
     * Возврат неизменяемой копии списка позиций (List.copyOf).
     * Защищает внутреннее состояние агрегата от модификации извне в обход методов addProduct/removeProduct.
     */
    public List<OrderItem> getItems() { return List.copyOf(items); }

    public OrderStatus getStatus() { return status; }
}
