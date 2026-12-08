package ru.edu.pr09;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Аналитический сервис продаж на базе Stream API, Comparator и Optional.
 * Соблюдает правила R1-R5 (исходный список не изменяется, нет побочных эффектов).
 * Вариант 4:
 * - Часть А: порог «очень крупной» сделки в topSales установлен 200000.0 (граница включается).
 * - Часть Б: добавлен метод bestManager(List<Sale> sales) -> Optional<String>.
 */
public class SalesAnalyticsService {

    /** Порог «очень крупной» сделки по Варианту 4 (вместо базовых 50000.0). */
    public static final double LARGE_SALE_THRESHOLD = 200000.0;

    // topSales: filter (amount >= min), sorted (по убыванию amount, затем по manager), limit
    public List<Sale> topSales(List<Sale> sales, double min, int limit) {
        if (sales == null || limit <= 0) {
            return List.of();
        }
        return sales.stream()
                .filter(s -> s.amount() >= min)
                .sorted(Comparator.comparingDouble(Sale::amount).reversed()
                        .thenComparing(Sale::manager))
                .limit(limit)
                .collect(Collectors.toList());
    }

    /**
     * Вариант 4 (Часть А): выборка топ-N «очень крупных» сделок с порогом 200000.0 по умолчанию.
     */
    public List<Sale> topSales(List<Sale> sales, int limit) {
        return topSales(sales, LARGE_SALE_THRESHOLD, limit);
    }

    // maxSale: max с Comparator, возврат Optional<Sale> (R2)
    public Optional<Sale> maxSale(List<Sale> sales) {
        if (sales == null) {
            return Optional.empty();
        }
        return sales.stream()
                .max(Comparator.comparingDouble(Sale::amount));
    }

    // totalsByManager: groupingBy + summingDouble (R4)
    public Map<String, Double> totalsByManager(List<Sale> sales) {
        if (sales == null) {
            return Map.of();
        }
        return sales.stream()
                .collect(Collectors.groupingBy(
                        Sale::manager,
                        Collectors.summingDouble(Sale::amount)
                ));
    }

    // averageByRegion: filter, mapToDouble, average, orElse(0.0)
    public double averageByRegion(List<Sale> sales, String region) {
        if (sales == null || region == null) {
            return 0.0;
        }
        return sales.stream()
                .filter(s -> region.equals(s.region()))
                .mapToDouble(Sale::amount)
                .average()
                .orElse(0.0);
    }

    /**
     * Вариант 4 (Часть Б): возвращает имя менеджера с максимальной суммарной выручкой.
     * Для пустого или null списка возвращает Optional.empty() (R2).
     */
    public Optional<String> bestManager(List<Sale> sales) {
        if (sales == null || sales.isEmpty()) {
            return Optional.empty();
        }
        return totalsByManager(sales).entrySet().stream()
                .max(Comparator.comparingDouble(Map.Entry::getValue))
                .map(Map.Entry::getKey);
    }
}
