package ru.edu.pr06;

import java.util.Objects;

/**
 * Карточка позиции оборудования на складе.
 * Инкапсулирует данные о позиции и инварианты предметной области:
 * - code, name не могут быть null или пустыми (R8);
 * - category обязательна (R4);
 * - начальный остаток неотрицателен (R7);
 * - уменьшение остатка учитывает минимальный резерв 10 единиц (Вариант 4, Часть А / R2).
 */
public class StockItem {

    private final String code;
    private final String name;
    private final Category category;
    private int quantity;

    /**
     * Конструктор карточки складской позиции с валидацией инвариантов R7, R8.
     */
    public StockItem(String code, String name, Category category, int quantity) {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("code is null or blank");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("name is null or blank");
        }
        if (category == null) {
            throw new IllegalArgumentException("category is null");
        }
        if (quantity < 0) {
            throw new IllegalArgumentException("quantity must be >= 0");
        }

        this.code = code.trim();
        this.name = name.trim();
        this.category = category;
        this.quantity = quantity;
    }

    /**
     * TODO 1: Увеличение остатка позиции при поступлении на склад.
     *
     * @param q количество поступивших единиц (должно быть строго > 0)
     */
    public void increase(int q) {
        if (q <= 0) {
            throw new IllegalArgumentException("q must be > 0");
        }
        this.quantity += q;
    }

    /**
     * TODO 2 & Вариант 1 (Часть А): Уменьшение остатка позиции при выдаче.
     * Правило R2 (Вариант 1): минимальный резерв составляет 5 единиц.
     * Выдача не может уменьшить текущий остаток ниже установленного порога резерва.
     *
     * @param q количество выдаваемых единиц (должно быть строго > 0)
     */
    public void decrease(int q) {
        if (q <= 0) {
            throw new IllegalArgumentException("q must be > 0");
        }
        if (this.quantity - q < 5) {
            throw new IllegalArgumentException("quantity cannot become less than minimum reserve (5)");
        }
        this.quantity -= q;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public Category getCategory() {
        return category;
    }

    public int getQuantity() {
        return quantity;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        StockItem stockItem = (StockItem) o;
        return Objects.equals(code, stockItem.code);
    }

    @Override
    public int hashCode() {
        return Objects.hash(code);
    }

    @Override
    public String toString() {
        return "StockItem{" +
                "code='" + code + '\'' +
                ", name='" + name + '\'' +
                ", category=" + category +
                ", quantity=" + quantity +
                '}';
    }
}
