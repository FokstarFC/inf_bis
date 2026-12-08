package ru.edu.pr08;

import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * Валидация полей карточки клиента.
 * Правило R3: ИНН содержит ровно 10 или 12 цифр.
 * Правило R4: email содержит один символ @ и непустые части слева и справа.
 * Вариант 4 (Часть А и Б): проверка обязательного поля birthDate (ГГГГ-ММ-ДД)
 * и определение возрастной категории методом addAgeCategory.
 */
public class ClientValidator {

    public List<String> validate(ClientDraft d) {
        List<String> errors = new ArrayList<>();

        if (d == null) {
            errors.add("пустая запись клиента");
            return errors;
        }

        // Проверка ИНН (правило R3)
        String inn = d.inn();
        if (inn == null || inn.isEmpty()) {
            errors.add("ИНН не должен быть пустым");
        } else if (!isOnlyDigits(inn)) {
            errors.add("ИНН должен содержать только цифры");
        } else if (inn.length() != 10 && inn.length() != 12) {
            errors.add("ИНН должен содержать 10 или 12 цифр");
        }

        // Проверка наименования клиента
        String name = d.name();
        if (name == null || name.isEmpty()) {
            errors.add("наименование не должно быть пустым");
        }

        // Проверка email (правило R4)
        String email = d.email();
        if (email == null || email.isEmpty()) {
            errors.add("email не должен быть пустым");
        } else {
            int atCount = 0;
            int atPos = -1;
            for (int i = 0; i < email.length(); i++) {
                if (email.charAt(i) == '@') {
                    atCount++;
                    atPos = i;
                }
            }
            if (atCount != 1) {
                errors.add("email должен содержать один символ @");
            } else {
                if (atPos == 0) {
                    errors.add("email: пустая левая часть");
                }
                if (atPos == email.length() - 1) {
                    errors.add("email: пустая правая часть");
                }
            }
        }

        // Проверка даты рождения (Вариант 4, Часть А)
        String birthDate = d.birthDate();
        if (birthDate == null || birthDate.isEmpty()) {
            errors.add("дата рождения не должна быть пустой");
        } else if (!isValidBirthDate(birthDate)) {
            errors.add("дата рождения должна быть корректной в формате ГГГГ-ММ-ДД и не в будущем");
        }

        return errors;
    }

    /**
     * Вариант 4 (Часть Б): возвращает возрастную категорию клиента по дате рождения:
     * "до 18", "18–65" или "старше 65".
     */
    public String addAgeCategory(String birthDate) {
        if (!isValidBirthDate(birthDate)) {
            throw new IllegalArgumentException("некорректная дата рождения: " + birthDate);
        }
        LocalDate birth = LocalDate.parse(birthDate);
        int age = Period.between(birth, LocalDate.now()).getYears();
        if (age < 18) {
            return "до 18";
        }
        if (age <= 65) {
            return "18–65";
        }
        return "старше 65";
    }

    public boolean isValidBirthDate(String birthDate) {
        if (birthDate == null || birthDate.length() != 10) {
            return false;
        }
        if (birthDate.charAt(4) != '-' || birthDate.charAt(7) != '-') {
            return false;
        }
        try {
            LocalDate parsed = LocalDate.parse(birthDate);
            return !parsed.isAfter(LocalDate.now());
        } catch (DateTimeParseException e) {
            return false;
        }
    }

    private boolean isOnlyDigits(String text) {
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c < '0' || c > '9') {
                return false;
            }
        }
        return true;
    }
}
