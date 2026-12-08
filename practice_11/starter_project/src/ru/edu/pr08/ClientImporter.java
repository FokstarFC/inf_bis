package ru.edu.pr08;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Координатор пакетного импорта клиентов из CSV-файла.
 * Реализует правила R1, R5, R6, R7, R8 с использованием try-with-resources.
 */
public class ClientImporter {

    private final ClientCsvParser parser = new ClientCsvParser();
    private final ClientValidator validator = new ClientValidator();
    private final ClientRepository repository;

    public ClientImporter(ClientRepository r) {
        this.repository = r;
    }

    public ImportResult importFile(Path path) throws IOException {
        // Правило R7: ошибка открытия файла завершает импорт целиком
        if (path == null || !Files.exists(path)) {
            throw new IOException("Файл не найден: " + path);
        }

        ImportResult result = new ImportResult();

        // Обязательный try-with-resources для гарантированного закрытия файла
        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String line;
            int lineNumber = 0;

            while ((line = reader.readLine()) != null) {
                lineNumber++;

                // Правило R1: первая строка - заголовок, пропускается
                if (lineNumber == 1) {
                    continue;
                }

                // Пустые строки и комментарии игнорируются
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                    continue;
                }

                // Правило R6: try/catch внутри цикла, ошибка одной строки не останавливает импорт
                try {
                    ClientDraft draft = parser.parse(line, lineNumber);
                    if (draft == null) {
                        continue;
                    }

                    List<String> validationErrors = validator.validate(draft);
                    if (!validationErrors.isEmpty()) {
                        String reason = joinMessages(validationErrors);
                        result.addError(new ImportError(lineNumber, reason));
                        continue;
                    }

                    // Правило R8: дубликат ИНН отклоняется с записью в errors
                    if (repository.findByInn(draft.inn()) != null) {
                        result.addError(new ImportError(lineNumber, "дубликат ИНН: " + draft.inn()));
                        continue;
                    }

                    Client client = new Client(draft.inn(), draft.name(), draft.email(), draft.birthDate());
                    repository.save(client);
                    result.addAccepted();
                } catch (IllegalArgumentException e) {
                    // Правило R5: локализация ошибки с номером строки и причиной
                    String msg = e.getMessage();
                    String prefix = "строка " + lineNumber + ": ";
                    if (msg != null && msg.startsWith(prefix)) {
                        msg = msg.substring(prefix.length());
                    }
                    result.addError(new ImportError(lineNumber, msg));
                }
            }
        }

        return result;
    }

    private String joinMessages(List<String> messages) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < messages.size(); i++) {
            if (i > 0) {
                sb.append("; ");
            }
            sb.append(messages.get(i));
        }
        return sb.toString();
    }
}
