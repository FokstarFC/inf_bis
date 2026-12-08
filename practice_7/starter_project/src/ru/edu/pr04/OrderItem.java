package ru.edu.pr04;

/**
 * Позиция заказа (строка в спецификации).
 * Связывает ссылку на товар (Product) и количество заказываемых единиц (quantity).
 */
public class OrderItem {
    private final Product product; // Ссылка на товар (неизменяема)
    private int quantity;          // Количество единиц (диапазон от 1 до 100)

    /**
     * Конструктор позиции заказа с валидацией товара и количества.
     */
    public OrderItem(Product product, int quantity) {
        if (product == null) {
            throw new IllegalArgumentException("Product cannot be null");
        }
        this.product = product;
        setQuantity(quantity);
    }

    /**
     * Приватный метод установки количества с проверкой допустимого диапазона [1, 100].
     */
    private void setQuantity(int quantity) {
        if (quantity < 1 || quantity > 100) {
            throw new IllegalArgumentException("Quantity must be in range [1, 100], got " + quantity);
        }
        this.quantity = quantity;
    }

    /**
     * Увеличение количества товара в позиции на положительную дельту.
     */
    public void increase(int delta) {
        if (delta <= 0) {
            throw new IllegalArgumentException("Delta must be > 0, got " + delta);
        }
        setQuantity(this.quantity + delta);
    }

    /**
     * Вычисление стоимости данной позиции (цена товара * количество).
     */
    public double getLineTotal() {
        return product.getPrice() * quantity;
    }

    public Product getProduct() { return product; }
    public int getQuantity() { return quantity; }
}
