package ru.edu.pr11;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Автоматические тесты JUnit 5 для BonusCalculator.
 * Покрывают бизнес-правила R1-R5, граничные условия и Вариант 4 (граница KPI 90 и addKpiBoundaryTest).
 *
 * Студент: Аниканов Никита (ЭФБО-12-25, Вариант 4)
 */
class BonusCalculatorTest {

    // R1: базовый расчёт премии (повышенный коэффициент при KPI = 90 по Варианту 4)
    @Test
    void basicHighKpiBonusCalculation() {
        BonusCalculator calc = new BonusCalculator();
        EmployeePerformance p = new EmployeePerformance(100000, 90, 4, 2);

        double actual = calc.calculate(p);

        assertEquals(15000.0, actual, 0.01);
    }

    // R1: состав премии (повышенный KPI + рейтинг 5 + стаж > 5)
    @Test
    void rateCompositionTest() {
        BonusCalculator calc = new BonusCalculator();
        EmployeePerformance p = new EmployeePerformance(100000, 90, 5, 6);

        double actual = calc.calculate(p);

        assertEquals(22000.0, actual, 0.01);
    }

    // R1: влияние рейтинга 5 (надбавка 0.05)
    @Test
    void ratingFiveAddsFivePercentBonus() {
        BonusCalculator calc = new BonusCalculator();
        EmployeePerformance r4 = new EmployeePerformance(100000, 90, 4, 2);
        EmployeePerformance r5 = new EmployeePerformance(100000, 90, 5, 2);

        double bonus4 = calc.calculate(r4);
        double bonus5 = calc.calculate(r5);

        assertEquals(15000.0, bonus4, 0.01);
        assertEquals(20000.0, bonus5, 0.01);
        assertEquals(5000.0, bonus5 - bonus4, 0.01);
    }

    // R1 + граница стажа: 5 лет без надбавки, 6 лет с надбавкой 0.02
    @Test
    void yearsBoundaryFiveVsSix() {
        BonusCalculator calc = new BonusCalculator();
        EmployeePerformance y5 = new EmployeePerformance(100000, 90, 4, 5);
        EmployeePerformance y6 = new EmployeePerformance(100000, 90, 4, 6);

        double bonus5 = calc.calculate(y5);
        double bonus6 = calc.calculate(y6);

        assertEquals(15000.0, bonus5, 0.01);
        assertEquals(17000.0, bonus6, 0.01);
        assertEquals(2000.0, bonus6 - bonus5, 0.01);
    }

    // R2 + R5 (дефект 1): отрицательная зарплата должна отклоняться исключением
    @Test
    void negativeSalaryMustBeRejected() {
        BonusCalculator calc = new BonusCalculator();
        EmployeePerformance p = new EmployeePerformance(-1, 90, 4, 2);

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> calc.calculate(p)
        );
        assertNotNull(ex);
    }

    // R2 + R5: отрицательный KPI должен отклоняться исключением
    @Test
    void negativeKpiMustBeRejected() {
        BonusCalculator calc = new BonusCalculator();
        EmployeePerformance p = new EmployeePerformance(100000, -1, 4, 2);

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> calc.calculate(p)
        );
        assertNotNull(ex);
    }

    // R2 + R5: KPI больше 100 должен отклоняться исключением
    @Test
    void kpiAboveMaximumMustBeRejected() {
        BonusCalculator calc = new BonusCalculator();
        EmployeePerformance p = new EmployeePerformance(100000, 101, 4, 2);

        assertThrows(IllegalArgumentException.class, () -> calc.calculate(p));
    }

    // R2 + R5 (дефект 3): рейтинг меньше 1 должен отклоняться
    @Test
    void ratingBelowMinimumMustBeRejected() {
        BonusCalculator calc = new BonusCalculator();
        EmployeePerformance p = new EmployeePerformance(100000, 90, 0, 2);

        assertThrows(IllegalArgumentException.class, () -> calc.calculate(p));
    }

    // R2 + R5 (дефект 3): рейтинг больше 5 должен отклоняться
    @Test
    void ratingAboveMaximumMustBeRejected() {
        BonusCalculator calc = new BonusCalculator();
        EmployeePerformance p = new EmployeePerformance(100000, 90, 6, 2);

        assertThrows(IllegalArgumentException.class, () -> calc.calculate(p));
    }

    // R2 + R5 (дефект 4): отрицательный стаж должен отклоняться
    @Test
    void negativeYearsMustBeRejected() {
        BonusCalculator calc = new BonusCalculator();
        EmployeePerformance p = new EmployeePerformance(100000, 90, 4, -1);

        assertThrows(IllegalArgumentException.class, () -> calc.calculate(p));
    }

    // R2 (допустимая граница): нулевая зарплата допустима, премия равна 0
    @Test
    void zeroSalaryIsAllowed() {
        BonusCalculator calc = new BonusCalculator();
        EmployeePerformance p = new EmployeePerformance(0, 90, 4, 2);

        assertEquals(0.0, calc.calculate(p), 0.01);
    }

    // R2 (допустимая граница): стаж 0 лет допустим, надбавки нет
    @Test
    void zeroYearsIsAllowed() {
        BonusCalculator calc = new BonusCalculator();
        EmployeePerformance p = new EmployeePerformance(100000, 90, 4, 0);

        assertEquals(15000.0, calc.calculate(p), 0.01);
    }

    // R3 + Вариант 4 (Часть А): граница KPI 89.99 vs 90.00
    @Test
    void boundaryAtNinetyPercent() {
        BonusCalculator calc = new BonusCalculator();
        EmployeePerformance below = new EmployeePerformance(100000, 89.99, 4, 2);
        EmployeePerformance atBoundary = new EmployeePerformance(100000, 90.00, 4, 2);

        assertEquals(5000.0, calc.calculate(below), 0.01);
        assertEquals(15000.0, calc.calculate(atBoundary), 0.01);
    }

    // R3 + Вариант 4 (Часть А): параметризованный тест границы KPI
    @ParameterizedTest
    @CsvSource({
        "0.00, 5000.0",
        "80.00, 5000.0",
        "85.00, 5000.0",
        "89.99, 5000.0",
        "90.00, 15000.0",
        "90.01, 15000.0",
        "100.00, 15000.0"
    })
    void kpiBoundaryParameterized(double kpi, double expectedBonus) {
        BonusCalculator calc = new BonusCalculator();
        EmployeePerformance p = new EmployeePerformance(100000, kpi, 4, 2);

        assertEquals(expectedBonus, calc.calculate(p), 0.01);
    }

    // R4: проверка независимости тестов (собственные данные и экземпляр сервиса)
    @Test
    void testOrderIndependenceTest() {
        BonusCalculator calc = new BonusCalculator();
        EmployeePerformance p1 = new EmployeePerformance(50000, 92, 3, 3);
        EmployeePerformance p2 = new EmployeePerformance(100000, 70, 5, 2);

        assertEquals(7500.0, calc.calculate(p1), 0.01);
        assertEquals(10000.0, calc.calculate(p2), 0.01);
    }

    // Вариант 4 (Часть Б): метод-проверка границы KPI (ниже, ровно на границе и выше)
    void addKpiBoundaryTest(double boundary) {
        BonusCalculator calc = new BonusCalculator();
        double below = calc.calculate(new EmployeePerformance(100000, boundary - 0.01, 4, 2));
        double at = calc.calculate(new EmployeePerformance(100000, boundary, 4, 2));
        double above = calc.calculate(new EmployeePerformance(100000, boundary + 0.01, 4, 2));

        assertEquals(5000.0, below, 0.01);
        assertEquals(15000.0, at, 0.01);
        assertEquals(15000.0, above, 0.01);
    }

    @Test
    void kpiBoundaryVariantTest() {
        addKpiBoundaryTest(90.0);
    }
}
