package ru.edu.pr08;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;

/**
 * Тестовый раннер для Практической работы №11.
 * Содержит:
 * 1. 22 unit-проверки (18 базовых + 4 проверки Варианта 4);
 * 2. Data-driven режим проверки по файлу data/sample.csv;
 * 3. Интерактивный режим (--interactive) для защиты работы.
 *
 * Студент: Аниканов Никита
 * Группа: ЭФБО-12-25
 * Вариант: 4
 */
public class SelfCheck {

    public static void main(String[] args) {
        if (args.length > 0 && ("--interactive".equalsIgnoreCase(args[0]) || "-i".equalsIgnoreCase(args[0]))) {
            runInteractiveMode();
            return;
        }

        System.out.println("==================================================");
        System.out.println("   ПРАКТИЧЕСКАЯ РАБОТА №11. ТЕСТЫ SELFCHECK");
        System.out.println("   Вариант 4 (ЭФБО-12-25, Аниканов Никита)");
        System.out.println("==================================================\n");

        System.out.println("=== РЕЖИМ 1: Unit-проверки (18 базовых + Вариант 4) ===");
        // Демонстрация создания record Client и автоматических accessor-методов (показатель 1)
        Client demoClient = new Client("7712345678", "ООО Ромашка", "info@r.ru", "1995-05-14");
        System.out.println("DEMO Client record: inn=" + demoClient.inn()
                + ", name=" + demoClient.name()
                + ", email=" + demoClient.email()
                + ", birthDate=" + demoClient.birthDate());

        int pass = 0;
        int totalTests = 22;

        ClientCsvParser parser = new ClientCsvParser();
        ClientValidator validator = new ClientValidator();

        // 1. ClientCsvParser: корректная строка (4 поля с birthDate по Варианту 4)
        try {
            ClientDraft d = parser.parse("1234567890;Иван;ivan@mail.ru;1995-05-14", 2);
            if (d != null && "1234567890".equals(d.inn()) && "1995-05-14".equals(d.birthDate())) {
                System.out.println("PASS 01: ClientCsvParser.parse: корректная строка -> ClientDraft с inn=1234567890");
                pass++;
            } else {
                System.out.println("FAIL 01: неверный результат разбора");
            }
        } catch (Exception e) {
            System.out.println("FAIL 01: " + e.getMessage());
        }

        // 2. ClientCsvParser: неверное количество полей (2 вместо 4)
        try {
            parser.parse("1234567890;Иван", 2);
            System.out.println("FAIL 02: ожидалось IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            if (e.getMessage().contains("ожидается 4 поля")) {
                System.out.println("PASS 02: ClientCsvParser.parse: 2 поля вместо 4 -> IAE (" + e.getMessage() + ")");
                pass++;
            } else {
                System.out.println("FAIL 02: неверное сообщение: " + e.getMessage());
            }
        } catch (Exception e) {
            System.out.println("FAIL 02: " + e.getMessage());
        }

        // 3. ClientCsvParser: пустая строка -> пропуск (null)
        try {
            ClientDraft d = parser.parse("   ", 3);
            if (d == null) {
                System.out.println("PASS 03: ClientCsvParser.parse: пустая строка -> пропуск (null)");
                pass++;
            } else {
                System.out.println("FAIL 03: пустая строка не вернула null");
            }
        } catch (Exception e) {
            System.out.println("FAIL 03: " + e.getMessage());
        }

        // 4. ClientValidator: ИНН 10 цифр -> OK
        try {
            List<String> errs = validator.validate(new ClientDraft("1234567890", "Иван", "ivan@mail.ru", "1995-05-14"));
            if (errs.isEmpty()) {
                System.out.println("PASS 04: ClientValidator.validate: ИНН 10 цифр -> валидный");
                pass++;
            } else {
                System.out.println("FAIL 04: неожиданные ошибки: " + errs);
            }
        } catch (Exception e) {
            System.out.println("FAIL 04: " + e.getMessage());
        }

        // 5. ClientValidator: ИНН 12 цифр -> OK
        try {
            List<String> errs = validator.validate(new ClientDraft("123456789012", "Анна", "anna@mail.ru", "1990-10-01"));
            if (errs.isEmpty()) {
                System.out.println("PASS 05: ClientValidator.validate: ИНН 12 цифр -> валидный");
                pass++;
            } else {
                System.out.println("FAIL 05: неожиданные ошибки: " + errs);
            }
        } catch (Exception e) {
            System.out.println("FAIL 05: " + e.getMessage());
        }

        // 6. ClientValidator: ИНН 11 цифр -> ошибка длины ИНН
        try {
            List<String> errs = validator.validate(new ClientDraft("12345678901", "Иван", "ivan@mail.ru", "1995-05-14"));
            if (!errs.isEmpty() && errs.get(0).contains("10 или 12 цифр")) {
                System.out.println("PASS 06: ClientValidator.validate: ИНН 11 цифр -> ошибка (" + errs.get(0) + ")");
                pass++;
            } else {
                System.out.println("FAIL 06: ожидалась ошибка длины ИНН, получено: " + errs);
            }
        } catch (Exception e) {
            System.out.println("FAIL 06: " + e.getMessage());
        }

        // 7. ClientValidator: ИНН с буквами -> ошибка
        try {
            List<String> errs = validator.validate(new ClientDraft("12345abc90", "Иван", "ivan@mail.ru", "1995-05-14"));
            if (!errs.isEmpty() && errs.get(0).contains("только цифры")) {
                System.out.println("PASS 07: ClientValidator.validate: ИНН с буквами -> ошибка (" + errs.get(0) + ")");
                pass++;
            } else {
                System.out.println("FAIL 07: ожидалась ошибка про цифры ИНН, получено: " + errs);
            }
        } catch (Exception e) {
            System.out.println("FAIL 07: " + e.getMessage());
        }

        // 8. ClientValidator: email с @ -> OK
        try {
            List<String> errs = validator.validate(new ClientDraft("1234567890", "Иван", "info@r.ru", "1995-05-14"));
            if (errs.isEmpty()) {
                System.out.println("PASS 08: ClientValidator.validate: email с @ -> валидный");
                pass++;
            } else {
                System.out.println("FAIL 08: неожиданные ошибки: " + errs);
            }
        } catch (Exception e) {
            System.out.println("FAIL 08: " + e.getMessage());
        }

        // 9. ClientValidator: email без @ -> ошибка
        try {
            List<String> errs = validator.validate(new ClientDraft("1234567890", "Иван", "infor.ru", "1995-05-14"));
            if (!errs.isEmpty() && errs.get(0).contains("@")) {
                System.out.println("PASS 09: ClientValidator.validate: email без @ -> ошибка (" + errs.get(0) + ")");
                pass++;
            } else {
                System.out.println("FAIL 09: ожидалась ошибка про @, получено: " + errs);
            }
        } catch (Exception e) {
            System.out.println("FAIL 09: " + e.getMessage());
        }

        // 10. ClientValidator: email с пустой левой частью -> ошибка
        try {
            List<String> errs = validator.validate(new ClientDraft("1234567890", "Иван", "@mail.ru", "1995-05-14"));
            if (!errs.isEmpty() && errs.get(0).contains("пустая левая часть")) {
                System.out.println("PASS 10: ClientValidator.validate: пустая левая часть email -> ошибка (" + errs.get(0) + ")");
                pass++;
            } else {
                System.out.println("FAIL 10: ожидалась ошибка пустой левой части, получено: " + errs);
            }
        } catch (Exception e) {
            System.out.println("FAIL 10: " + e.getMessage());
        }

        // 11. ClientImporter: импорт корректного файла (3 строки)
        try {
            String csv = "inn;name;email;birthDate\n"
                    + "7701234567;ООО Альфа;a@a.ru;1990-01-15\n"
                    + "781234567890;Петрова Анна;b@b.ru;1985-06-20\n"
                    + "9876543210;Сидоров Пётр;c@c.ru;1972-12-01\n";
            ImportResult res = runImportWithTempFile(csv);
            if (res.accepted() == 3 && res.rejected() == 0) {
                System.out.println("PASS 11: ClientImporter.importFile: корректный файл -> accepted=3, rejected=0");
                pass++;
            } else {
                System.out.println("FAIL 11: accepted=" + res.accepted() + ", rejected=" + res.rejected());
            }
        } catch (Exception e) {
            System.out.println("FAIL 11: " + e.getMessage());
        }

        // 12. ClientImporter: импорт с 2 плохими строками (продолжение после ошибок, R6)
        try {
            String csv = "inn;name;email;birthDate\n"
                    + "123;Плохой ИНН;a@a.ru;1990-01-15\n"
                    + "7701234567;Хороший Клиент;ok@a.ru;1991-02-20\n"
                    + "7701234568;Плохой Email;no_at;1992-03-25\n";
            ImportResult res = runImportWithTempFile(csv);
            if (res.accepted() == 1 && res.rejected() == 2
                    && res.errors().get(0).lineNumber() == 2
                    && res.errors().get(1).lineNumber() == 4) {
                System.out.println("PASS 12: ClientImporter.importFile: 2 ошибки + 1 OK -> accepted=1, rejected=2, номера строк сохранены");
                pass++;
            } else {
                System.out.println("FAIL 12: accepted=" + res.accepted() + ", errors=" + res.errors());
            }
        } catch (Exception e) {
            System.out.println("FAIL 12: " + e.getMessage());
        }

        // 13. ClientImporter: несуществующий файл -> IOException (R7)
        try {
            ClientImporter importer = new ClientImporter(new ClientRepository());
            importer.importFile(Path.of("non_existent_file_12345.csv"));
            System.out.println("FAIL 13: ожидалось IOException");
        } catch (IOException e) {
            System.out.println("PASS 13: ClientImporter.importFile: несуществующий файл -> IOException (" + e.getMessage() + ")");
            pass++;
        } catch (Exception e) {
            System.out.println("FAIL 13: неверный тип исключения: " + e);
        }

        // 14. ClientImporter: заголовок пропускается (R1)
        try {
            String csv = "inn;name;email;birthDate\n"
                    + "7701234567;Клиент 1;a@a.ru;1990-01-15\n"
                    + "7701234568;Клиент 2;b@b.ru;1991-02-20\n";
            ImportResult res = runImportWithTempFile(csv);
            if (res.accepted() == 2 && res.rejected() == 0) {
                System.out.println("PASS 14: ClientImporter.importFile: заголовок пропущен -> accepted=2");
                pass++;
            } else {
                System.out.println("FAIL 14: accepted=" + res.accepted() + ", rejected=" + res.rejected());
            }
        } catch (Exception e) {
            System.out.println("FAIL 14: " + e.getMessage());
        }

        // 15. ClientImporter: дубликат ИНН отклоняется (R8)
        try {
            String csv = "inn;name;email;birthDate\n"
                    + "7701234567;Клиент 1;a@a.ru;1990-01-15\n"
                    + "7701234567;Дубликат;b@b.ru;1991-02-20\n";
            ImportResult res = runImportWithTempFile(csv);
            if (res.accepted() == 1 && res.rejected() == 1 && res.errors().get(0).message().contains("дубликат")) {
                System.out.println("PASS 15: ClientImporter.importFile: дубликат ИНН -> отклонен (accepted=1, rejected=1)");
                pass++;
            } else {
                System.out.println("FAIL 15: accepted=" + res.accepted() + ", errors=" + res.errors());
            }
        } catch (Exception e) {
            System.out.println("FAIL 15: " + e.getMessage());
        }

        // 16. ClientImporter: пустые строки и комментарии игнорируются
        try {
            String csv = "inn;name;email;birthDate\n"
                    + "# комментарий\n"
                    + "\n"
                    + "7701234567;Клиент 1;a@a.ru;1990-01-15\n"
                    + "   \n";
            ImportResult res = runImportWithTempFile(csv);
            if (res.accepted() == 1 && res.rejected() == 0) {
                System.out.println("PASS 16: ClientImporter.importFile: пустые строки и комментарии игнорируются");
                pass++;
            } else {
                System.out.println("FAIL 16: accepted=" + res.accepted() + ", rejected=" + res.rejected());
            }
        } catch (Exception e) {
            System.out.println("FAIL 16: " + e.getMessage());
        }

        // 17. ImportResult: подсчёт accepted и rejected
        try {
            ImportResult r = new ImportResult();
            for (int i = 0; i < 5; i++) {
                r.addAccepted();
            }
            r.addError(new ImportError(3, "ошибка 1"));
            r.addError(new ImportError(5, "ошибка 2"));
            if (r.accepted() == 5 && r.rejected() == 2 && r.errors().size() == 2) {
                System.out.println("PASS 17: ImportResult: accepted=5, rejected=2 -> геттеры возвращают верные значения");
                pass++;
            } else {
                System.out.println("FAIL 17: неверные счётчики ImportResult");
            }
        } catch (Exception e) {
            System.out.println("FAIL 17: " + e.getMessage());
        }

        // 18. ImportResult / ImportError: формат локализации ошибки «строка N: причина» (R5)
        try {
            ImportError err = new ImportError(5, "ИНН должен содержать 10 или 12 цифр");
            if ("строка 5: ИНН должен содержать 10 или 12 цифр".equals(err.toString())) {
                System.out.println("PASS 18: ImportError.toString: формат локализации R5 -> \"" + err + "\"");
                pass++;
            } else {
                System.out.println("FAIL 18: неверный формат: " + err);
            }
        } catch (Exception e) {
            System.out.println("FAIL 18: " + e.getMessage());
        }

        // 19. Вариант 4 (Часть А): пустая, неформатная и будущая birthDate отклоняются валидатором
        try {
            List<String> errsEmpty = validator.validate(new ClientDraft("1234567890", "Иван", "a@a.ru", ""));
            List<String> errsFormat = validator.validate(new ClientDraft("1234567890", "Иван", "a@a.ru", "15.05.1995"));
            List<String> errsFuture = validator.validate(new ClientDraft("1234567890", "Иван", "a@a.ru", "2099-01-01"));
            if (!errsEmpty.isEmpty() && !errsFormat.isEmpty() && !errsFuture.isEmpty()) {
                System.out.println("PASS 19: Вариант 4 (Часть А): пустая, неформатная и будущая birthDate отклонены");
                pass++;
            } else {
                System.out.println("FAIL 19: невалидная дата рождения прошла проверку");
            }
        } catch (Exception e) {
            System.out.println("FAIL 19: " + e.getMessage());
        }

        // 20. Вариант 4 (Часть А): импорт записи с некорректной birthDate фиксирует ошибку и продолжает цикл
        try {
            String csv = "inn;name;email;birthDate\n"
                    + "7701234567;Плохая Дата;a@a.ru;2001-02-30\n"
                    + "7701234568;Хорошая Дата;b@b.ru;1995-05-14\n";
            ImportResult res = runImportWithTempFile(csv);
            if (res.accepted() == 1 && res.rejected() == 1 && res.errors().get(0).lineNumber() == 2) {
                System.out.println("PASS 20: Вариант 4 (Часть А): ошибка поля birthDate локализована в строке 2, импорт продолжен");
                pass++;
            } else {
                System.out.println("FAIL 20: accepted=" + res.accepted() + ", errors=" + res.errors());
            }
        } catch (Exception e) {
            System.out.println("FAIL 20: " + e.getMessage());
        }

        // 21. Вариант 4 (Часть Б): addAgeCategory возвращает "до 18", "18–65", "старше 65"
        try {
            String c1 = validator.addAgeCategory("2015-05-10");
            String c2 = validator.addAgeCategory("1995-05-10");
            String c3 = validator.addAgeCategory("1950-05-10");
            if ("до 18".equals(c1) && "18–65".equals(c2) && "старше 65".equals(c3)) {
                System.out.println("PASS 21: Вариант 4 (Часть Б): addAgeCategory -> \"" + c1 + "\", \"" + c2 + "\", \"" + c3 + "\"");
                pass++;
            } else {
                System.out.println("FAIL 21: получено: " + c1 + ", " + c2 + ", " + c3);
            }
        } catch (Exception e) {
            System.out.println("FAIL 21: " + e.getMessage());
        }

        // 22. Вариант 4 (Часть Б): addAgeCategory отклоняет некорректную дату (IAE)
        try {
            validator.addAgeCategory("1995/05/10");
            System.out.println("FAIL 22: ожидалось IllegalArgumentException при неверном формате даты");
        } catch (IllegalArgumentException e) {
            System.out.println("PASS 22: Вариант 4 (Часть Б): addAgeCategory(\"1995/05/10\") -> IAE (" + e.getMessage() + ")");
            pass++;
        } catch (Exception e) {
            System.out.println("FAIL 22: неверный тип исключения: " + e);
        }

        System.out.println("--------------------------------------------------");
        System.out.printf("Итог Unit-тестов: %d / %d PASS%n", pass, totalTests);
        System.out.println("--------------------------------------------------\n");

        runDataDrivenTests();
    }

    private static ImportResult runImportWithTempFile(String content) throws IOException {
        Path tempFile = Files.createTempFile("pr11_test_", ".csv");
        try {
            Files.writeString(tempFile, content, StandardCharsets.UTF_8);
            ClientImporter importer = new ClientImporter(new ClientRepository());
            return importer.importFile(tempFile);
        } finally {
            Files.deleteIfExists(tempFile);
        }
    }

    private static void runDataDrivenTests() {
        System.out.println("=== РЕЖИМ 2: Data-Driven тестирование (data/sample.csv) ===");
        String[] candidatePaths = {
            "data/sample.csv",
            "starter_project/data/sample.csv",
            "practice_11/starter_project/data/sample.csv",
            "practice_11/data/sample.csv",
            "../data/sample.csv"
        };

        Path file = null;
        for (int i = 0; i < candidatePaths.length; i++) {
            Path p = Path.of(candidatePaths[i]);
            if (Files.exists(p)) {
                file = p;
                break;
            }
        }

        if (file == null) {
            System.out.println("FAIL: Файл data/sample.csv не найден.");
            return;
        }

        ClientCsvParser parser = new ClientCsvParser();
        ClientValidator validator = new ClientValidator();
        ClientRepository repo = new ClientRepository();

        int passed = 0;
        int total = 0;
        int lineNumber = 0;

        try (BufferedReader br = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String line;
            while ((line = br.readLine()) != null) {
                lineNumber++;
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                    continue;
                }
                if (lineNumber == 1 && trimmed.startsWith("inn;name;email")) {
                    continue;
                }

                int lastSep = line.lastIndexOf(';');
                if (lastSep < 0) {
                    continue;
                }
                String dataPart = line.substring(0, lastSep);
                String expected = line.substring(lastSep + 1).trim();
                total++;

                String actualStatus;
                String details;
                try {
                    ClientDraft draft = parser.parse(dataPart, lineNumber);
                    List<String> errs = validator.validate(draft);
                    if (!errs.isEmpty()) {
                        actualStatus = "ERR";
                        details = errs.get(0);
                    } else if (repo.findByInn(draft.inn()) != null) {
                        actualStatus = "ERR";
                        details = "дубликат ИНН: " + draft.inn();
                    } else {
                        repo.save(new Client(draft.inn(), draft.name(), draft.email(), draft.birthDate()));
                        actualStatus = "OK";
                        details = "принят клиент " + draft.inn() + " (" + validator.addAgeCategory(draft.birthDate()) + ")";
                    }
                } catch (IllegalArgumentException e) {
                    actualStatus = "ERR";
                    details = e.getMessage();
                }

                boolean match;
                if ("OK".equals(expected)) {
                    match = "OK".equals(actualStatus);
                } else {
                    match = "ERR".equals(actualStatus);
                }

                if (match) {
                    System.out.printf("PASS data/%02d (строка %d): %s -> %s (ожидалось: %s)%n",
                            total, lineNumber, actualStatus, details, expected);
                    passed++;
                } else {
                    System.out.printf("FAIL data/%02d (строка %d): %s -> %s (ожидалось: %s)%n",
                            total, lineNumber, actualStatus, details, expected);
                }
            }
        } catch (IOException e) {
            System.out.println("Ошибка чтения sample.csv: " + e.getMessage());
        }

        System.out.println("--------------------------------------------------");
        System.out.printf("Итог Data-Driven: %d / %d PASS%n", passed, total);
        System.out.println("--------------------------------------------------\n");
    }

    private static void runInteractiveMode() {
        ClientRepository repository = new ClientRepository();
        ClientImporter importer = new ClientImporter(repository);
        ClientCsvParser parser = new ClientCsvParser();
        ClientValidator validator = new ClientValidator();
        Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8);

        System.out.println("==================================================");
        System.out.println("   ИНТЕРАКТИВНЫЙ РЕЖИМ ИМПОРТА КЛИЕНТОВ (ПР11)");
        System.out.println("   Вариант 4 (ЭФБО-12-25, Аниканов Никита)");
        System.out.println("   Введите путь к CSV-файлу или строку клиента:");
        System.out.println("   Пример строки: 7701234567;ООО Альфа;info@a.ru;1995-05-14");
        System.out.println("   Для выхода введите 'exit'");
        System.out.println("==================================================");

        int inputLine = 0;
        while (true) {
            System.out.print("\nВвод (путь к файлу или inn;name;email;birthDate) > ");
            if (!scanner.hasNextLine()) {
                break;
            }
            String input = scanner.nextLine().trim();
            if (input.isEmpty() || "exit".equalsIgnoreCase(input) || "quit".equalsIgnoreCase(input)) {
                System.out.println("Завершение интерактивного режима.");
                break;
            }

            if (input.contains(";")) {
                inputLine++;
                try {
                    ClientDraft draft = parser.parse(input, inputLine);
                    List<String> errs = validator.validate(draft);
                    if (!errs.isEmpty()) {
                        System.out.println("=> Ошибка валидации: " + errs);
                    } else if (repository.findByInn(draft.inn()) != null) {
                        System.out.println("=> Отклонено: дубликат ИНН " + draft.inn());
                    } else {
                        Client client = new Client(draft.inn(), draft.name(), draft.email(), draft.birthDate());
                        repository.save(client);
                        String category = validator.addAgeCategory(client.birthDate());
                        System.out.println("=> Принято и сохранено: " + client + " | Возрастная категория: " + category);
                    }
                } catch (IllegalArgumentException e) {
                    System.out.println("=> Ошибка разбора: " + e.getMessage());
                }
            } else {
                try {
                    ImportResult res = importer.importFile(Path.of(input));
                    System.out.println("=> Импорт завершён: accepted=" + res.accepted() + ", rejected=" + res.rejected());
                    List<ImportError> errs = res.errors();
                    for (int i = 0; i < errs.size(); i++) {
                        System.out.println("   - " + errs.get(i));
                    }
                } catch (IOException e) {
                    System.out.println("=> Ошибка файла (R7): " + e.getMessage());
                }
            }
        }
    }
}
