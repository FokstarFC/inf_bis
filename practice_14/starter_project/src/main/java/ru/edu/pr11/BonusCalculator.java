package ru.edu.pr11;

/**
 * Сервис расчёта премии сотрудника.
 * Исправлены 4 логических дефекта исходного проекта по правилам R1-R5.
 * Вариант 4 (Часть А): граница повышенного коэффициента KPI изменена с 80 на 90 (kpi >= 90).
 */
public class BonusCalculator {

    /** Граница повышенного коэффициента KPI по Варианту 4 (90.0 вместо 80.0). */
    public static final double HIGH_KPI_BOUNDARY = 90.0;

    public double calculate(EmployeePerformance p) {
        if (p == null) {
            throw new IllegalArgumentException("R2: employee performance must not be null");
        }
        // Исправление дефекта 1 (R2): отрицательная зарплата отклоняется исключением
        if (p.salary() < 0) {
            throw new IllegalArgumentException("R2: salary must be >= 0");
        }
        // Исправление валидации KPI (R2): диапазон [0, 100]
        if (p.kpiPercent() < 0 || p.kpiPercent() > 100) {
            throw new IllegalArgumentException("R2: kpiPercent must be between 0 and 100");
        }
        // Исправление дефекта 3 (R2): рейтинг должен быть в диапазоне [1, 5]
        if (p.rating() < 1 || p.rating() > 5) {
            throw new IllegalArgumentException("R2: rating must be between 1 and 5");
        }
        // Исправление дефекта 4 (R2): стаж не может быть отрицательным
        if (p.years() < 0) {
            throw new IllegalArgumentException("R2: years must be >= 0");
        }

        // Исправление дефекта 2 (R3) + Вариант 4 (Часть А): граница KPI >= 90.0 включается
        double rate = p.kpiPercent() >= HIGH_KPI_BOUNDARY ? 0.15 : 0.05;
        if (p.rating() == 5) {
            rate += 0.05;
        }
        if (p.years() > 5) {
            rate += 0.02;
        }

        return p.salary() * rate;
    }
}
