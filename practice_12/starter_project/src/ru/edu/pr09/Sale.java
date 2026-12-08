package ru.edu.pr09;

/**
 * Запись о продаже (иммутабельный record).
 */
public record Sale(String id, String manager, String region, double amount) {
}
