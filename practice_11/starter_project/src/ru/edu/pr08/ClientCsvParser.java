package ru.edu.pr08;

/**
 * Разбор одной строки CSV в черновик ClientDraft.
 * Правило R2: разделитель ";", используется split(";", -1).
 * Вариант 4 (Часть А): ожидается 4 поля (inn;name;email;birthDate).
 */
public class ClientCsvParser {

    public ClientDraft parse(String line, int lineNumber) {
        if (line == null || line.trim().isEmpty()) {
            return null;
        }

        String[] parts = line.split(";", -1);
        if (parts.length != 4) {
            throw new IllegalArgumentException(
                    "строка " + lineNumber + ": ожидается 4 поля, получено " + parts.length
            );
        }

        for (int i = 0; i < parts.length; i++) {
            String field = parts[i];
            if (!field.equals(field.trim())) {
                throw new IllegalArgumentException(
                        "строка " + lineNumber + ": лишние пробелы в поле #" + (i + 1)
                );
            }
        }

        String inn = parts[0];
        String name = parts[1];
        String email = parts[2];
        String birthDate = parts[3];

        return new ClientDraft(inn, name, email, birthDate);
    }
}
