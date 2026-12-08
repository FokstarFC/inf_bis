package ru.edu.pr08;

/**
 * Карточка клиента (иммутабельный record).
 * Вариант 4 (Часть А): добавлено обязательное поле birthDate (дата рождения в формате ГГГГ-ММ-ДД).
 */
public record Client(String inn, String name, String email, String birthDate) {
}
