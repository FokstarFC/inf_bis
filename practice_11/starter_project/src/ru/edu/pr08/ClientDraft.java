package ru.edu.pr08;

/**
 * Черновик карточки клиента после разбора строки CSV до валидации.
 * Вариант 4 (Часть А): добавлено поле birthDate (ГГГГ-ММ-ДД).
 */
public record ClientDraft(String inn, String name, String email, String birthDate) {
}
