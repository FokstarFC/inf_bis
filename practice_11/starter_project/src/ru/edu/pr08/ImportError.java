package ru.edu.pr08;

/**
 * Запись об ошибке импорта с номером строки и причиной (правило R5).
 */
public record ImportError(int lineNumber, String message) {

    @Override
    public String toString() {
        return "строка " + lineNumber + ": " + message;
    }
}
