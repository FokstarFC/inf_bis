package ru.edu.pr04;

/**
 * Класс товара в каталоге оборудования.
 * Является иммутабельным (все поля private final, сеттеров нет).
 */
public class Product {
    private final String id;       // Уникальный идентификатор (артикул) товара
    private final String name;     // Наименование товара
    private final double price;    // Цена за единицу товара (в рублях)

    /**
     * Конструктор с fail-fast проверкой инвариантов (правила R1, R2).
     */
    public Product(String id, String name, double price) {
        // Проверка артикула: не null и не пустая строка
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Product id cannot be null or blank");
        }
        // Проверка наименования: не null и не пустая строка
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Product name cannot be null or blank");
        }
        // Проверка цены: строго положительное число
        if (price <= 0) {
            throw new IllegalArgumentException("Product price must be > 0, got " + price);
        }
        this.id = id;
        this.name = name;
        this.price = price;
    }

    // Геттеры для доступа к закрытым полям (без сеттеров, чтобы сохранить иммутабельность)
    public String getId() { return id; }
    public String getName() { return name; }
    public double getPrice() { return price; }
}
