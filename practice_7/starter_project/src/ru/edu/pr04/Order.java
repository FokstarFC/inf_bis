package ru.edu.pr04;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;

public class Order {
    private final Employee employee;
    private final List<OrderItem> items = new ArrayList<>();
    private OrderStatus status = OrderStatus.DRAFT;

    public Order(Employee employee) {
        this.employee = Objects.requireNonNull(employee, "Employee cannot be null");
    }

    public void addProduct(Product product, int quantity) {
        if (status == OrderStatus.CONFIRMED) {
            throw new IllegalStateException("Cannot add product to CONFIRMED order");
        }
        if (product == null) {
            throw new IllegalArgumentException("Product cannot be null");
        }

        for (OrderItem item : items) {
            if (item.getProduct().getId().equals(product.getId())) {
                throw new IllegalStateException("Duplicate product addition is forbidden (Variant 4): " + product.getId());
            }
        }

        items.add(new OrderItem(product, quantity));
    }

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

    public double total() {
        double sum = 0.0;
        for (OrderItem item : items) {
            sum += item.getLineTotal();
        }
        return sum;
    }

    public void confirm() {
        if (status == OrderStatus.CONFIRMED) {
            throw new IllegalStateException("Order is already CONFIRMED");
        }
        if (items.isEmpty()) {
            throw new IllegalStateException("Cannot confirm empty order");
        }
        this.status = OrderStatus.CONFIRMED;
    }

    public int addPositionCount() {
        return items.size();
    }

    public Employee getEmployee() { return employee; }
    public List<OrderItem> getItems() { return List.copyOf(items); }
    public OrderStatus getStatus() { return status; }
}