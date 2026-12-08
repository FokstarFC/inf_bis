package ru.edu.pr11;

/**
 * Иммутабельный record с показателями эффективности сотрудника.
 */
public record EmployeePerformance(double salary, double kpiPercent, int rating, int years) {
}
