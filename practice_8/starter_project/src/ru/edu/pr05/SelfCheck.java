package ru.edu.pr05;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

/**
 * Тестовый раннер для Практической работы №8 (Вариант 4).
 * Содержит:
 * 1. 18 базовых unit-проверок R1–R10.
 * 2. 4+ проверки индивидуального Варианта 4 (Часть А и Часть Б).
 * 3. Data-driven режим чтения data/sample.csv.
 * 4. Интерактивный режим для демонстрации и защиты.
 */
public class SelfCheck {

    public static void main(String[] args) {
        System.out.println("==================================================");
        System.out.println("   ПРАКТИЧЕСКАЯ РАБОТА №8. ТЕСТЫ SELFCHECK");
        System.out.println("   Вариант 4 (ЭФБО-12-25, Аниканов Никита)");
        System.out.println("==================================================\n");

        System.out.println("=== РЕЖИМ 1: Unit-проверки (18 базовых + 6 Вариант 4) ===");
        int pass = 0;
        int totalTests = 24;

        LocalDate futureStart = LocalDate.now().plusDays(2);
        LocalDate futureEnd = LocalDate.now().plusDays(5);

        // --- 18 БАЗОВЫХ ПРОВЕРОК (R1–R10) ---

        // 1. Конструктор: корректные данные
        try {
            BusinessTrip trip = new BusinessTrip("T-01", futureStart, futureEnd);
            if (trip.getStatus() == TripStatus.DRAFT && "T-01".equals(trip.getId())) {
                System.out.println("PASS 01: Конструктор: корректные данные -> DRAFT");
                pass++;
            } else {
                System.out.println("FAIL 01: Неверный начальный статус");
            }
        } catch (Exception e) {
            System.out.println("FAIL 01: Исключение: " + e.getMessage());
        }

        // 2. Конструктор: id = null (R1)
        try {
            new BusinessTrip(null, futureStart, futureEnd);
            System.out.println("FAIL 02: Ожидался IllegalArgumentException при id=null");
        } catch (IllegalArgumentException e) {
            System.out.println("PASS 02: Конструктор: id=null -> IAE (" + e.getMessage() + ")");
            pass++;
        } catch (Exception e) {
            System.out.println("FAIL 02: Неверный тип исключения: " + e);
        }

        // 3. Конструктор: id = "" (R1)
        try {
            new BusinessTrip("   ", futureStart, futureEnd);
            System.out.println("FAIL 03: Ожидался IllegalArgumentException при пустом id");
        } catch (IllegalArgumentException e) {
            System.out.println("PASS 03: Конструктор: id=\"\" -> IAE (" + e.getMessage() + ")");
            pass++;
        } catch (Exception e) {
            System.out.println("FAIL 03: Неверный тип исключения: " + e);
        }

        // 4. Конструктор: start = null (R2)
        try {
            new BusinessTrip("T-02", null, futureEnd);
            System.out.println("FAIL 04: Ожидался IllegalArgumentException при start=null");
        } catch (IllegalArgumentException e) {
            System.out.println("PASS 04: Конструктор: start=null -> IAE (" + e.getMessage() + ")");
            pass++;
        } catch (Exception e) {
            System.out.println("FAIL 04: Неверный тип исключения: " + e);
        }

        // 5. Конструктор: start > end (R2)
        try {
            new BusinessTrip("T-03", futureEnd, futureStart);
            System.out.println("FAIL 05: Ожидался IllegalArgumentException при start > end");
        } catch (IllegalArgumentException e) {
            System.out.println("PASS 05: Конструктор: start > end -> IAE (" + e.getMessage() + ")");
            pass++;
        } catch (Exception e) {
            System.out.println("FAIL 05: Неверный тип исключения: " + e);
        }

        // 6. submit: из DRAFT (R3)
        try {
            BusinessTrip trip = new BusinessTrip("T-04", futureStart, futureEnd);
            trip.submit();
            if (trip.getStatus() == TripStatus.SUBMITTED) {
                System.out.println("PASS 06: submit: DRAFT -> SUBMITTED");
                pass++;
            } else {
                System.out.println("FAIL 06: Статус не SUBMITTED");
            }
        } catch (Exception e) {
            System.out.println("FAIL 06: Исключение: " + e.getMessage());
        }

        // 7. submit: из SUBMITTED (R3 нарушение)
        try {
            BusinessTrip trip = new BusinessTrip("T-05", futureStart, futureEnd);
            trip.submit();
            trip.submit();
            System.out.println("FAIL 07: Ожидался IllegalStateException при повторном submit");
        } catch (IllegalStateException e) {
            System.out.println("PASS 07: submit: повторный submit -> ISE (" + e.getMessage() + ")");
            pass++;
        } catch (Exception e) {
            System.out.println("FAIL 07: Неверный тип исключения: " + e);
        }

        // 8. approve: из SUBMITTED (R5)
        try {
            BusinessTrip trip = new BusinessTrip("T-06", futureStart, futureEnd);
            trip.submit();
            trip.approve();
            if (trip.getStatus() == TripStatus.APPROVED) {
                System.out.println("PASS 08: approve: SUBMITTED -> APPROVED");
                pass++;
            } else {
                System.out.println("FAIL 08: Статус не APPROVED");
            }
        } catch (Exception e) {
            System.out.println("FAIL 08: Исключение: " + e.getMessage());
        }

        // 9. approve: из DRAFT (R5 нарушение)
        try {
            BusinessTrip trip = new BusinessTrip("T-07", futureStart, futureEnd);
            trip.approve();
            System.out.println("FAIL 09: Ожидался IllegalStateException при approve из DRAFT");
        } catch (IllegalStateException e) {
            System.out.println("PASS 09: approve: из DRAFT -> ISE (" + e.getMessage() + ")");
            pass++;
        } catch (Exception e) {
            System.out.println("FAIL 09: Неверный тип исключения: " + e);
        }

        // 10. reject: с причиной >= 10 символов из SUBMITTED (R5, R6)
        try {
            BusinessTrip trip = new BusinessTrip("T-08", futureStart, futureEnd);
            trip.submit();
            trip.reject("Причина отклонения заявки 100%");
            if (trip.getStatus() == TripStatus.REJECTED && trip.getRejectionReason() != null) {
                System.out.println("PASS 10: reject: с причиной 10+ символов -> REJECTED");
                pass++;
            } else {
                System.out.println("FAIL 10: Статус не REJECTED или причина не сохранена");
            }
        } catch (Exception e) {
            System.out.println("FAIL 10: Исключение: " + e.getMessage());
        }

        // 11. reject: с причиной < 10 символов (R6 нарушение)
        try {
            BusinessTrip trip = new BusinessTrip("T-09", futureStart, futureEnd);
            trip.submit();
            trip.reject("Коротко");
            System.out.println("FAIL 11: Ожидался IllegalArgumentException при длине причины < 10");
        } catch (IllegalArgumentException e) {
            System.out.println("PASS 11: reject: длина причины < 10 -> IAE (" + e.getMessage() + ")");
            pass++;
        } catch (Exception e) {
            System.out.println("FAIL 11: Неверный тип исключения: " + e);
        }

        // 12. reject: из DRAFT (R5 нарушение)
        try {
            BusinessTrip trip = new BusinessTrip("T-10", futureStart, futureEnd);
            trip.reject("Корректная длинная причина отклонения");
            System.out.println("FAIL 12: Ожидался IllegalStateException при reject из DRAFT");
        } catch (IllegalStateException e) {
            System.out.println("PASS 12: reject: из DRAFT -> ISE (" + e.getMessage() + ")");
            pass++;
        } catch (Exception e) {
            System.out.println("FAIL 12: Неверный тип исключения: " + e);
        }

        // 13. cancel: из DRAFT (R7)
        try {
            BusinessTrip trip = new BusinessTrip("T-11", futureStart, futureEnd);
            trip.cancel();
            if (trip.getStatus() == TripStatus.CANCELLED) {
                System.out.println("PASS 13: cancel: из DRAFT -> CANCELLED");
                pass++;
            } else {
                System.out.println("FAIL 13: Статус не CANCELLED");
            }
        } catch (Exception e) {
            System.out.println("FAIL 13: Исключение: " + e.getMessage());
        }

        // 14. cancel: из COMPLETED (R7 нарушение)
        try {
            BusinessTrip trip = new BusinessTrip("T-12", futureStart, futureEnd);
            trip.submit();
            trip.approve();
            trip.complete(futureEnd.plusDays(1));
            trip.cancel();
            System.out.println("FAIL 14: Ожидался IllegalStateException при cancel из COMPLETED");
        } catch (IllegalStateException e) {
            System.out.println("PASS 14: cancel: из COMPLETED -> ISE (" + e.getMessage() + ")");
            pass++;
        } catch (Exception e) {
            System.out.println("FAIL 14: Неверный тип исключения: " + e);
        }

        // 15. complete: из APPROVED и today >= end (R8, R9)
        try {
            BusinessTrip trip = new BusinessTrip("T-13", futureStart, futureEnd);
            trip.submit();
            trip.approve();
            trip.complete(futureEnd.minusDays(1));
            if (trip.getStatus() == TripStatus.COMPLETED) {
                System.out.println("PASS 15: complete: today >= end -> COMPLETED");
                pass++;
            } else {
                System.out.println("FAIL 15: Статус не COMPLETED");
            }
        } catch (Exception e) {
            System.out.println("FAIL 15: Исключение: " + e.getMessage());
        }

        // 16. complete: из SUBMITTED (R8 нарушение)
        try {
            BusinessTrip trip = new BusinessTrip("T-14", futureStart, futureEnd);
            trip.submit();
            trip.complete(futureEnd.plusDays(1));
            System.out.println("FAIL 16: Ожидался IllegalStateException при complete из SUBMITTED");
        } catch (IllegalStateException e) {
            System.out.println("PASS 16: complete: из SUBMITTED -> ISE (" + e.getMessage() + ")");
            pass++;
        } catch (Exception e) {
            System.out.println("FAIL 16: Неверный тип исключения: " + e);
        }

        // 17. complete: today < end (R9 нарушение)
        try {
            BusinessTrip trip = new BusinessTrip("T-15", futureStart, futureEnd);
            trip.submit();
            trip.approve();
            trip.complete(futureStart);
            System.out.println("FAIL 17: Ожидался IllegalStateException при today < end");
        } catch (IllegalStateException e) {
            System.out.println("PASS 17: complete: today < end -> ISE (" + e.getMessage() + ")");
            pass++;
        } catch (Exception e) {
            System.out.println("FAIL 17: Неверный тип исключения: " + e);
        }

        // 18. getRejectionReason: после reject с причиной
        try {
            BusinessTrip trip = new BusinessTrip("T-16", futureStart, futureEnd);
            trip.submit();
            String expectedReason = "Несоответствие целям квартального плана";
            trip.reject(expectedReason);
            if (expectedReason.equals(trip.getRejectionReason())) {
                System.out.println("PASS 18: getRejectionReason: возвращает сохранённую причину");
                pass++;
            } else {
                System.out.println("FAIL 18: Причина не совпадает");
            }
        } catch (Exception e) {
            System.out.println("FAIL 18: Исключение: " + e.getMessage());
        }

        // --- ДОПОЛНИТЕЛЬНЫЕ ПРОВЕРКИ ВАРИАНТА 4 ---

        // 19. Вариант 4 (Часть А): Конструктор - start в прошлом (вчера)
        try {
            LocalDate pastDate = LocalDate.now().minusDays(1);
            new BusinessTrip("T-V4-01", pastDate, futureEnd);
            System.out.println("FAIL 19: Ожидался IllegalArgumentException при start в прошлом");
        } catch (IllegalArgumentException e) {
            System.out.println("PASS 19 (Вариант 4 Часть А): start в прошлом -> IAE (" + e.getMessage() + ")");
            pass++;
        } catch (Exception e) {
            System.out.println("FAIL 19: Неверный тип исключения: " + e);
        }

        // 20. Вариант 4 (Часть А): Конструктор - start сегодня (не строго в будущем)
        try {
            LocalDate today = LocalDate.now();
            new BusinessTrip("T-V4-02", today, futureEnd);
            System.out.println("FAIL 20: Ожидался IllegalArgumentException при start = today");
        } catch (IllegalArgumentException e) {
            System.out.println("PASS 20 (Вариант 4 Часть А): start = today -> IAE (" + e.getMessage() + ")");
            pass++;
        } catch (Exception e) {
            System.out.println("FAIL 20: Неверный тип исключения: " + e);
        }

        // 21. Вариант 4 (Часть Б): addIsValidDateRange возвращает true для дат в будущем
        try {
            BusinessTrip trip = new BusinessTrip("T-V4-03", futureStart, futureEnd);
            boolean valid = trip.addIsValidDateRange();
            boolean validStatic = BusinessTrip.addIsValidDateRange(trip);
            if (valid && validStatic) {
                System.out.println("PASS 21 (Вариант 4 Часть Б): addIsValidDateRange(trip) -> true");
                pass++;
            } else {
                System.out.println("FAIL 21: addIsValidDateRange вернул false для корректной заявки");
            }
        } catch (Exception e) {
            System.out.println("FAIL 21: Исключение: " + e.getMessage());
        }

        // 22. Вариант 4 (Часть Б): addIsValidDateRange возвращает false для null или неверных дат
        try {
            boolean r1 = BusinessTrip.addIsValidDateRange(null);
            if (!r1) {
                System.out.println("PASS 22 (Вариант 4 Часть Б): addIsValidDateRange(null) -> false");
                pass++;
            } else {
                System.out.println("FAIL 22: Ожидался false при null");
            }
        } catch (Exception e) {
            System.out.println("FAIL 22: Исключение: " + e.getMessage());
        }

        // 23. BusinessTripService: создание и регистрация заявки
        try {
            BusinessTripService service = new BusinessTripService();
            BusinessTrip trip = service.create("S-01", futureStart, futureEnd);
            if (trip != null && service.getAllTrips().size() == 1) {
                System.out.println("PASS 23: BusinessTripService.create -> создана и зарегистрирована");
                pass++;
            } else {
                System.out.println("FAIL 23: Заявка не сохранена в сервисе");
            }
        } catch (Exception e) {
            System.out.println("FAIL 23: Исключение: " + e.getMessage());
        }

        // 24. BusinessTripService: поиск по статусу findByStatus
        try {
            BusinessTripService service = new BusinessTripService();
            BusinessTrip t1 = service.create("S-02", futureStart, futureEnd);
            BusinessTrip t2 = service.create("S-03", futureStart, futureEnd);
            t1.submit();
            List<BusinessTrip> submitted = service.findByStatus(TripStatus.SUBMITTED);
            List<BusinessTrip> draft = service.findByStatus(TripStatus.DRAFT);
            if (submitted.size() == 1 && draft.size() == 1 && service.addIsValidDateRange(t1)) {
                System.out.println("PASS 24: BusinessTripService.findByStatus -> корректный список");
                pass++;
            } else {
                System.out.println("FAIL 24: Ошибка фильтрации по статусу");
            }
        } catch (Exception e) {
            System.out.println("FAIL 24: Исключение: " + e.getMessage());
        }

        System.out.println("\n--------------------------------------------------");
        System.out.println("Итог Unit-тестирования: " + pass + " / " + totalTests + " PASS");
        System.out.println("--------------------------------------------------\n");

        System.out.println("=== РЕЖИМ 2: Data-Driven тестирование (sample.csv) ===");
        runDataDrivenTests();

        if (args.length > 0 && "--interactive".equals(args[0])) {
            System.out.println("\n=== РЕЖИМ 3: Интерактивный режим ===");
            runInteractiveMode();
        }
    }

    /**
     * Data-driven тестирование на основе CSV-файла data/sample.csv.
     */
    private static void runDataDrivenTests() {
        String csvPath = "data/sample.csv";
        if (!new File(csvPath).exists()) {
            csvPath = "starter_project/data/sample.csv";
        }

        try {
            List<String> lines = Files.readAllLines(Paths.get(csvPath));
            BusinessTripService service = new BusinessTripService();
            int passed = 0;
            int total = 0;

            for (int i = 0; i < lines.size(); i++) {
                String raw = lines.get(i).trim();
                if (raw.isEmpty() || raw.startsWith("#") || i == 0) {
                    continue;
                }

                String[] parts = raw.split(";", -1);
                if (parts.length < 5) {
                    continue;
                }

                total++;
                String id = parts[0].trim();
                String startStr = parts[1].trim();
                String endStr = parts[2].trim();
                String action = parts[3].trim().toUpperCase();
                String expected = parts[4].trim();

                try {
                    LocalDate start = LocalDate.parse(startStr);
                    LocalDate end = LocalDate.parse(endStr);
                    BusinessTrip trip = service.create(id, start, end);

                    // Выполняем действие
                    switch (action) {
                        case "SUBMIT" -> trip.submit();
                        case "APPROVE" -> trip.approve();
                        case "REJECT" -> trip.reject("Стандартная причина отклонения заявки");
                        case "CANCEL" -> trip.cancel();
                        case "COMPLETE" -> trip.complete(end.plusDays(1));
                        default -> throw new IllegalArgumentException("Неизвестное действие: " + action);
                    }

                    if (expected.startsWith("OK")) {
                        if (expected.contains(trip.getStatus().name())) {
                            System.out.printf("PASS data/%02d: %s -> %s OK (status=%s)%n",
                                    total, id, action, trip.getStatus());
                            passed++;
                        } else {
                            System.out.printf("FAIL data/%02d: %s -> ожидали %s, получили %s%n",
                                    total, id, expected, trip.getStatus());
                        }
                    } else {
                        System.out.printf("FAIL data/%02d: %s -> Ожидалась ошибка %s, но операция выполнена%n",
                                total, id, expected);
                    }

                } catch (Exception e) {
                    if (expected.startsWith("SKIP") || expected.startsWith("ERROR")) {
                        System.out.printf("PASS data/%02d: %s -> Ожидаемое исключение (%s): %s%n",
                                total, id, e.getClass().getSimpleName(), e.getMessage());
                        passed++;
                    } else {
                        System.out.printf("FAIL data/%02d: %s -> Неожиданная ошибка: %s%n",
                                total, id, e.getMessage());
                    }
                }
            }

            System.out.println("--------------------------------------------------");
            System.out.printf("Итог Data-Driven: %d / %d PASS%n", passed, total);
            System.out.println("Всего заявок в сервисе: " + service.getAllTrips().size());
            System.out.println("--------------------------------------------------");

        } catch (Exception e) {
            System.out.println("Ошибка при чтении sample.csv: " + e.getMessage());
        }
    }

    /**
     * Интерактивный консольный режим для демонстрации преподавателю.
     */
    private static void runInteractiveMode() {
        Scanner scanner = new Scanner(System.in);
        BusinessTripService service = new BusinessTripService();
        BusinessTrip currentTrip = null;

        System.out.println("Команды:");
        System.out.println("  create <id> <start> <end>  - создать заявку (напр. create T-99 2027-05-01 2027-05-05)");
        System.out.println("  submit                     - отправить на согласование (DRAFT -> SUBMITTED)");
        System.out.println("  approve                    - согласовать (SUBMITTED -> APPROVED)");
        System.out.println("  reject <reason>            - отклонить с причиной (SUBMITTED -> REJECTED)");
        System.out.println("  cancel                     - отменить заявку");
        System.out.println("  complete <YYYY-MM-DD>      - завершить командировку");
        System.out.println("  valid                      - проверить даты по Варианту 4 (addIsValidDateRange)");
        System.out.println("  status                     - показать статус текущей заявки");
        System.out.println("  list                       - показать все заявки в сервисе");
        System.out.println("  exit                       - выйти");
        System.out.print("> ");

        while (scanner.hasNextLine()) {
            String line = scanner.nextLine().trim();
            if ("exit".equalsIgnoreCase(line) || line.isEmpty()) {
                break;
            }

            String[] tokens = line.split("\\s+", 2);
            String cmd = tokens[0].toLowerCase();
            String arg = (tokens.length > 1) ? tokens[1].trim() : "";

            try {
                switch (cmd) {
                    case "create" -> {
                        String[] parts = arg.split("\\s+");
                        if (parts.length < 3) {
                            System.out.println("Использование: create <id> <YYYY-MM-DD> <YYYY-MM-DD>");
                        } else {
                            LocalDate s = LocalDate.parse(parts[1]);
                            LocalDate e = LocalDate.parse(parts[2]);
                            currentTrip = service.create(parts[0], s, e);
                            System.out.println("Создана заявка: " + currentTrip);
                        }
                    }
                    case "submit" -> {
                        if (currentTrip == null) throw new IllegalStateException("Сначала создайте заявку");
                        currentTrip.submit();
                        System.out.println("Успешно: статус " + currentTrip.getStatus());
                    }
                    case "approve" -> {
                        if (currentTrip == null) throw new IllegalStateException("Сначала создайте заявку");
                        currentTrip.approve();
                        System.out.println("Успешно: статус " + currentTrip.getStatus());
                    }
                    case "reject" -> {
                        if (currentTrip == null) throw new IllegalStateException("Сначала создайте заявку");
                        currentTrip.reject(arg);
                        System.out.println("Успешно: статус REJECTED, причина: " + currentTrip.getRejectionReason());
                    }
                    case "cancel" -> {
                        if (currentTrip == null) throw new IllegalStateException("Сначала создайте заявку");
                        currentTrip.cancel();
                        System.out.println("Успешно: статус CANCELLED");
                    }
                    case "complete" -> {
                        if (currentTrip == null) throw new IllegalStateException("Сначала создайте заявку");
                        LocalDate date = arg.isEmpty() ? LocalDate.now() : LocalDate.parse(arg);
                        currentTrip.complete(date);
                        System.out.println("Успешно: статус COMPLETED");
                    }
                    case "valid" -> {
                        if (currentTrip == null) throw new IllegalStateException("Сначала создайте заявку");
                        boolean ok = service.addIsValidDateRange(currentTrip);
                        System.out.println("addIsValidDateRange: " + ok);
                    }
                    case "status" -> {
                        if (currentTrip == null) {
                            System.out.println("Заявка не выбрана.");
                        } else {
                            System.out.println("Текущая заявка: " + currentTrip);
                        }
                    }
                    case "list" -> {
                        System.out.println("Все заявки в сервисе (" + service.getAllTrips().size() + "):");
                        for (BusinessTrip t : service.getAllTrips()) {
                            System.out.println(" - " + t);
                        }
                    }
                    default -> System.out.println("Неизвестная команда: " + cmd);
                }
            } catch (Exception e) {
                System.out.println("Ошибка (" + e.getClass().getSimpleName() + "): " + e.getMessage());
            }

            System.out.print("> ");
        }
    }
}
