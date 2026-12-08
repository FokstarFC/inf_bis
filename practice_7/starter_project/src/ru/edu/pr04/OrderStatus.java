package ru.edu.pr04;

/**
 * Перечисление (enum) возможных состояний заказа.
 * Задаёт жизненный цикл заказа:
 * DRAFT -> черновик (разрешено добавление товаров);
 * CONFIRMED -> заказ подтверждён и зафиксирован.
 */
public enum OrderStatus {
    DRAFT,
    CONFIRMED
}
