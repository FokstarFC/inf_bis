package ru.edu.pr06;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Агрегат складского учёта оборудования.
 * Управляет каталогом позиций и историей складских операций:
 * - быстрый доступ к позиции по инвентарному коду за O(1) через Map<String, StockItem>;
 * - упорядоченное логирование операций прихода/расхода в List<StockMovement>;
 * - полная инкапсуляция внутренних структур данных (R6);
 * - контроль инвариантов бизнес-правил R1, R2, R3, R4, R5, R9.
 */
public class Warehouse {

    // Внутренние коллекции склада закрыты модификатором private (R6)
    private final Map<String, StockItem> items = new HashMap<>();
    private final List<StockMovement> movements = new ArrayList<>();

    /**
     * TODO 3: Добавление новой карточки оборудования на склад.
     * Правило R1: инвентарный код позиции должен быть уникален в пределах склада.
     * Правило R8: передаваемый объект не должен быть null.
     */
    public void addItem(StockItem item) {
        if (item == null) {
            throw new IllegalArgumentException("item is null");
        }
        if (items.containsKey(item.getCode())) {
            throw new IllegalArgumentException("code already exists: " + item.getCode());
        }
        items.put(item.getCode(), item);
    }

    /**
     * TODO 4: Регистрация поступления оборудования на склад (приход).
     * Правило R9: позиция с указанным кодом должна присутствовать в каталоге.
     * Правило R3: операция поступления фиксируется в журнале движений.
     */
    public void receive(String code, int q) {
        if (code == null) {
            throw new IllegalArgumentException("code is null");
        }
        StockItem item = items.get(code);
        if (item == null) {
            throw new IllegalArgumentException("code not found: " + code);
        }
        // Увеличение остатка (валидация q > 0 внутри increase)
        item.increase(q);
        // Фиксация события в журнале движений (R3)
        movements.add(new StockMovement(code, MovementType.RECEIVE, q));
    }

    /**
     * TODO 5: Регистрация выдачи оборудования со склада (расход).
     * Правило R9: позиция с указанным кодом должна присутствовать в каталоге.
     * Правило R2 (Вариант 4): остаток не может стать меньше 10 единиц (проверка в decrease).
     * Правило R3: операция выдачи фиксируется в журнале движений.
     */
    public void issue(String code, int q) {
        if (code == null) {
            throw new IllegalArgumentException("code is null");
        }
        StockItem item = items.get(code);
        if (item == null) {
            throw new IllegalArgumentException("code not found: " + code);
        }
        // Уменьшение остатка (делегирование методу decrease с проверкой резерва R2)
        item.decrease(q);
        // Фиксация события в журнале движений (R3)
        movements.add(new StockMovement(code, MovementType.ISSUE, q));
    }

    /**
     * TODO 6: Поиск позиций оборудования по заданной категории.
     * Правило R5: возвращается новый независимый список (копия),
     * внешняя модификация которого не нарушает внутреннее состояние склада.
     */
    public List<StockItem> findByCategory(Category c) {
        List<StockItem> result = new ArrayList<>();
        if (c == null) {
            return result;
        }
        for (StockItem item : items.values()) {
            if (item.getCategory() == c) {
                result.add(item);
            }
        }
        return result;
    }

    /**
     * TODO 7: Формирование сводки суммарного количества оборудования по категориям.
     * Агрегирует остатки всех позиций в ассоциативный массив Map<Category, Integer>.
     */
    public Map<Category, Integer> totalsByCategory() {
        Map<Category, Integer> result = new HashMap<>();
        for (StockItem item : items.values()) {
            Category cat = item.getCategory();
            if (result.containsKey(cat)) {
                result.put(cat, result.get(cat) + item.getQuantity());
            } else {
                result.put(cat, item.getQuantity());
            }
        }
        return result;
    }

    /**
     * Вариант 1 (Часть Б): Поиск позиций с низким запасом (остаток < 10).
     * Обход коллекции items.values() и отбор позиций с quantity < 10.
     *
     * @return список позиций с остатком менее 10 единиц
     */
    public List<StockItem> addLowStockItems() {
        List<StockItem> result = new ArrayList<>();
        for (StockItem item : items.values()) {
            if (item.getQuantity() < 10) {
                result.add(item);
            }
        }
        return result;
    }

    /**
     * Вариант 1 (Часть Б): Статический метод анализа склада по условию спецификации.
     *
     * @param wh экземпляр склада (не должен быть null)
     * @return список позиций с остатком менее 10 единиц
     */
    public static List<StockItem> addLowStockItems(Warehouse wh) {
        if (wh == null) {
            return new ArrayList<>();
        }
        return wh.addLowStockItems();
    }

    /**
     * Подсчёт суммарного количества всех позиций оборудования на складе.
     * Выполняет классический обход коллекции items.values() и аккумулирует остатки.
     *
     * @return общее количество единиц оборудования на складе
     */
    public int addTotalQuantity() {
        int total = 0;
        for (StockItem item : items.values()) {
            total += item.getQuantity();
        }
        return total;
    }

    /**
     * Вариант 4 (Часть Б): Статический метод анализа склада по условию спецификации.
     *
     * @param wh экземпляр склада (не должен быть null)
     * @return общее количество единиц оборудования на складе
     */
    public static int addTotalQuantity(Warehouse wh) {
        if (wh == null) {
            throw new IllegalArgumentException("warehouse is null");
        }
        return wh.addTotalQuantity();
    }

    /**
     * Количество зарегистрированных наименований оборудования на складе (R6 безопасный геттер).
     */
    public int itemsCount() {
        return items.size();
    }

    /**
     * Общее количество зафиксированных складских операций в журнале (R6 безопасный геттер).
     */
    public int movementsCount() {
        return movements.size();
    }

    /**
     * Получение карточки позиции по инвентарному коду (или null, если позиция отсутствует).
     */
    public StockItem getItem(String code) {
        return items.get(code);
    }

    /**
     * Безопасное получение копии всех карточек склада для демонстрации и выгрузки (R6).
     */
    public List<StockItem> getAllItems() {
        return new ArrayList<>(items.values());
    }

    /**
     * Безопасное получение копии журнала движений для аудита и бухгалтерии (R6).
     */
    public List<StockMovement> getAllMovements() {
        return new ArrayList<>(movements);
    }
}
