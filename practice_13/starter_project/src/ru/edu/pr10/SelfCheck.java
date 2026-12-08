package ru.edu.pr10;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

/**
 * Тестовый раннер для Практической работы №13.
 * Включает:
 * 1. 22 unit-проверки (18 базовых + 4 проверки Варианта 4);
 * 2. Data-driven режим чтения data/sample.csv;
 * 3. Интерактивный режим (--interactive) чтения пути к CSV-файлу из System.in.
 *
 * Студент: Аниканов Никита
 * Группа: ЭФБО-12-25
 * Вариант: 4
 */
public class SelfCheck {

    private static final LocalDateTime FIXED_NOW = LocalDateTime.parse("2026-10-01T08:00");

    public static void main(String[] args) {
        if (args.length > 0 && ("--interactive".equalsIgnoreCase(args[0]) || "-i".equalsIgnoreCase(args[0]))) {
            runInteractiveMode();
            return;
        }

        System.out.println("==================================================");
        System.out.println("   ПРАКТИЧЕСКАЯ РАБОТА №13. ТЕСТЫ SELFCHECK");
        System.out.println("   Вариант 4 (ЭФБО-12-25, Аниканов Никита)");
        System.out.println("==================================================\n");

        System.out.println("=== РЕЖИМ 1: Unit-проверки (18 базовых + Вариант 4) ===");
        int pass = 0;
        int totalTests = 22;

        // 1. Booking: создание record с корректными данными, duration() > 0
        try {
            LocalDateTime s = LocalDateTime.parse("2026-10-01T10:00");
            LocalDateTime e = LocalDateTime.parse("2026-10-01T11:00");
            Booking b = new Booking("B-01", "R1", s, e);
            if (b.duration().toMinutes() == 60) {
                System.out.println("PASS 01: Booking создан (R1, 10:00-11:00), duration = 60 мин");
                pass++;
            } else {
                System.out.println("FAIL 01: неверная длительность " + b.duration());
            }
        } catch (Exception e) {
            System.out.println("FAIL 01: " + e.getMessage());
        }

        // 2. Booking: accessor-методы id(), roomId(), start(), end()
        try {
            LocalDateTime s = LocalDateTime.parse("2026-10-01T10:00");
            LocalDateTime e = LocalDateTime.parse("2026-10-01T11:00");
            Booking b = new Booking("B-01", "R1", s, e);
            if ("B-01".equals(b.id()) && "R1".equals(b.roomId())
                    && s.equals(b.start()) && e.equals(b.end())) {
                System.out.println("PASS 02: Booking accessor-методы id(), roomId(), start(), end() работают");
                pass++;
            } else {
                System.out.println("FAIL 02: неверные значения accessor-методов");
            }
        } catch (Exception e) {
            System.out.println("FAIL 02: " + e.getMessage());
        }

        // 3. overlaps: интервалы не пересекаются -> false
        try {
            BookingService service = new BookingService(new BookingRepository());
            Booking b = new Booking("B1", "R1",
                    LocalDateTime.parse("2026-10-01T10:00"),
                    LocalDateTime.parse("2026-10-01T11:00"));
            boolean res = service.overlaps(b,
                    LocalDateTime.parse("2026-10-01T13:00"),
                    LocalDateTime.parse("2026-10-01T14:30"));
            if (!res) {
                System.out.println("PASS 03: overlaps(10:00-11:00 и 13:00-14:30) -> false");
                pass++;
            } else {
                System.out.println("FAIL 03: ожидался false");
            }
        } catch (Exception e) {
            System.out.println("FAIL 03: " + e.getMessage());
        }

        // 4. overlaps: интервалы пересекаются частично -> true
        try {
            BookingService service = new BookingService(new BookingRepository());
            Booking b = new Booking("B1", "R1",
                    LocalDateTime.parse("2026-10-01T10:00"),
                    LocalDateTime.parse("2026-10-01T11:00"));
            boolean res = service.overlaps(b,
                    LocalDateTime.parse("2026-10-01T10:30"),
                    LocalDateTime.parse("2026-10-01T11:30"));
            if (res) {
                System.out.println("PASS 04: overlaps(10:00-11:00 и 10:30-11:30) -> true (R3)");
                pass++;
            } else {
                System.out.println("FAIL 04: ожидался true");
            }
        } catch (Exception e) {
            System.out.println("FAIL 04: " + e.getMessage());
        }

        // 5. overlaps: граничное касание endA == startB -> false (R4)
        try {
            BookingService service = new BookingService(new BookingRepository());
            Booking b = new Booking("B1", "R1",
                    LocalDateTime.parse("2026-10-01T10:00"),
                    LocalDateTime.parse("2026-10-01T11:00"));
            boolean res = service.overlaps(b,
                    LocalDateTime.parse("2026-10-01T11:00"),
                    LocalDateTime.parse("2026-10-01T12:00"));
            if (!res) {
                System.out.println("PASS 05: overlaps(10:00-11:00 и 11:00-12:00) -> false (граничное касание R4)");
                pass++;
            } else {
                System.out.println("FAIL 05: граничное касание ошибочно дало конфликт");
            }
        } catch (Exception e) {
            System.out.println("FAIL 05: " + e.getMessage());
        }

        // 6. overlaps: полное вложение нового интервала в существующий -> true
        try {
            BookingService service = new BookingService(new BookingRepository());
            Booking b = new Booking("B1", "R1",
                    LocalDateTime.parse("2026-10-01T10:00"),
                    LocalDateTime.parse("2026-10-01T12:00"));
            boolean res = service.overlaps(b,
                    LocalDateTime.parse("2026-10-01T10:30"),
                    LocalDateTime.parse("2026-10-01T11:00"));
            if (res) {
                System.out.println("PASS 06: overlaps(полное вложение 10:30-11:00 в 10:00-12:00) -> true");
                pass++;
            } else {
                System.out.println("FAIL 06: ожидался true");
            }
        } catch (Exception e) {
            System.out.println("FAIL 06: " + e.getMessage());
        }

        // 7. isAvailable: комната свободна -> true
        try {
            BookingService service = new BookingService(new BookingRepository());
            boolean avail = service.isAvailable("R1",
                    LocalDateTime.parse("2026-10-01T10:00"),
                    LocalDateTime.parse("2026-10-01T11:00"));
            if (avail) {
                System.out.println("PASS 07: isAvailable на пустом репозитории -> true");
                pass++;
            } else {
                System.out.println("FAIL 07: ожидался true");
            }
        } catch (Exception e) {
            System.out.println("FAIL 07: " + e.getMessage());
        }

        // 8. isAvailable: комната занята (конфликт) -> false
        try {
            BookingRepository repo = new BookingRepository();
            BookingService service = new BookingService(repo);
            service.book("B1", "R1",
                    LocalDateTime.parse("2026-10-01T10:00"),
                    LocalDateTime.parse("2026-10-01T11:00"),
                    FIXED_NOW);
            boolean avail = service.isAvailable("R1",
                    LocalDateTime.parse("2026-10-01T10:30"),
                    LocalDateTime.parse("2026-10-01T11:30"));
            if (!avail) {
                System.out.println("PASS 08: isAvailable при пересечении -> false");
                pass++;
            } else {
                System.out.println("FAIL 08: ожидался false");
            }
        } catch (Exception e) {
            System.out.println("FAIL 08: " + e.getMessage());
        }

        // 9. isAvailable: не изменяет репозиторий
        try {
            BookingRepository repo = new BookingRepository();
            BookingService service = new BookingService(repo);
            int before = repo.findByRoom("R1").size();
            boolean avail = service.isAvailable("R1",
                    LocalDateTime.parse("2026-10-01T12:00"),
                    LocalDateTime.parse("2026-10-01T13:00"));
            int after = repo.findByRoom("R1").size();
            if (avail && before == 0 && after == 0) {
                System.out.println("PASS 09: isAvailable только читает репозиторий (размер не изменился)");
                pass++;
            } else {
                System.out.println("FAIL 09: репозиторий изменился");
            }
        } catch (Exception e) {
            System.out.println("FAIL 09: " + e.getMessage());
        }

        // 10. book: корректное бронирование сохраняется в репозиторий
        try {
            BookingRepository repo = new BookingRepository();
            BookingService service = new BookingService(repo);
            Booking b = service.book("B-01", "R1",
                    LocalDateTime.parse("2026-10-01T10:00"),
                    LocalDateTime.parse("2026-10-01T11:00"),
                    FIXED_NOW);
            if (b != null && repo.findByRoom("R1").size() == 1) {
                System.out.println("PASS 10: book создал и сохранил бронирование B-01 (размер=1)");
                pass++;
            } else {
                System.out.println("FAIL 10: бронирование не сохранено");
            }
        } catch (Exception e) {
            System.out.println("FAIL 10: " + e.getMessage());
        }

        // 11. book: end <= start (R1) -> IllegalArgumentException
        try {
            BookingService service = new BookingService(new BookingRepository());
            service.book("B1", "R1",
                    LocalDateTime.parse("2026-10-01T14:00"),
                    LocalDateTime.parse("2026-10-01T14:00"),
                    FIXED_NOW);
            System.out.println("FAIL 11: ожидалось IllegalArgumentException (R1)");
        } catch (IllegalArgumentException e) {
            System.out.println("PASS 11: book(end == start) -> IAE (" + e.getMessage() + ")");
            pass++;
        }

        // 12. book: длительность меньше минимума (19 минут по Варианту 4) -> IAE (R2)
        try {
            BookingService service = new BookingService(new BookingRepository());
            service.book("B1", "R1",
                    LocalDateTime.parse("2026-10-01T13:00"),
                    LocalDateTime.parse("2026-10-01T13:19"),
                    FIXED_NOW);
            System.out.println("FAIL 12: ожидалось IllegalArgumentException для 19 минут");
        } catch (IllegalArgumentException e) {
            System.out.println("PASS 12: book(19 мин < 20 мин) -> IAE (" + e.getMessage() + ")");
            pass++;
        }

        // 13. book: длительность больше 8 часов (9 часов) -> IAE (R2)
        try {
            BookingService service = new BookingService(new BookingRepository());
            service.book("B1", "R1",
                    LocalDateTime.parse("2026-10-01T10:00"),
                    LocalDateTime.parse("2026-10-01T19:00"),
                    FIXED_NOW);
            System.out.println("FAIL 13: ожидалось IllegalArgumentException для 9 часов");
        } catch (IllegalArgumentException e) {
            System.out.println("PASS 13: book(9 часов > 8 часов) -> IAE (" + e.getMessage() + ")");
            pass++;
        }

        // 14. book: длительность ровно минимальная (20 минут по Варианту 4) -> OK (R2)
        try {
            BookingService service = new BookingService(new BookingRepository());
            Booking b = service.book("B1", "R1",
                    LocalDateTime.parse("2026-10-01T15:00"),
                    LocalDateTime.parse("2026-10-01T15:20"),
                    FIXED_NOW);
            if (b != null && b.duration().equals(Duration.ofMinutes(20))) {
                System.out.println("PASS 14: book(ровно 20 мин, граница Варианта 4) -> OK");
                pass++;
            } else {
                System.out.println("FAIL 14: неверный результат для 20 минут");
            }
        } catch (Exception e) {
            System.out.println("FAIL 14: " + e.getMessage());
        }

        // 15. book: длительность ровно 8 часов + переход через полночь -> OK (R2)
        try {
            BookingService service = new BookingService(new BookingRepository());
            Booking b = service.book("B1", "R1",
                    LocalDateTime.parse("2026-10-01T16:00"),
                    LocalDateTime.parse("2026-10-02T00:00"),
                    FIXED_NOW);
            if (b != null && b.duration().toMinutes() == 480) {
                System.out.println("PASS 15: book(8 часов через полночь 16:00-00:00) -> OK, duration=480 мин");
                pass++;
            } else {
                System.out.println("FAIL 15: неверная длительность через полночь");
            }
        } catch (Exception e) {
            System.out.println("FAIL 15: " + e.getMessage());
        }

        // 16. book: start в прошлом (R5) -> IllegalArgumentException
        try {
            BookingService service = new BookingService(new BookingRepository());
            service.book("B1", "R1",
                    LocalDateTime.parse("2020-01-01T10:00"),
                    LocalDateTime.parse("2020-01-01T11:00"),
                    FIXED_NOW);
            System.out.println("FAIL 16: ожидалось IllegalArgumentException (R5)");
        } catch (IllegalArgumentException e) {
            System.out.println("PASS 16: book(start в прошлом) -> IAE (" + e.getMessage() + ")");
            pass++;
        }

        // 17. book: конфликт с существующим бронированием (R3) -> IAE
        try {
            BookingRepository repo = new BookingRepository();
            BookingService service = new BookingService(repo);
            service.book("B1", "R1",
                    LocalDateTime.parse("2026-10-01T10:00"),
                    LocalDateTime.parse("2026-10-01T11:00"),
                    FIXED_NOW);
            service.book("B2", "R1",
                    LocalDateTime.parse("2026-10-01T10:30"),
                    LocalDateTime.parse("2026-10-01T11:30"),
                    FIXED_NOW);
            System.out.println("FAIL 17: ожидалось IllegalArgumentException (R3)");
        } catch (IllegalArgumentException e) {
            System.out.println("PASS 17: book(конфликт интервалов) -> IAE (" + e.getMessage() + ")");
            pass++;
        }

        // 18. book: граничное касание (R4) -> успех
        try {
            BookingRepository repo = new BookingRepository();
            BookingService service = new BookingService(repo);
            service.book("B1", "R1",
                    LocalDateTime.parse("2026-10-01T10:00"),
                    LocalDateTime.parse("2026-10-01T11:00"),
                    FIXED_NOW);
            Booking b2 = service.book("B2", "R1",
                    LocalDateTime.parse("2026-10-01T11:00"),
                    LocalDateTime.parse("2026-10-01T12:00"),
                    FIXED_NOW);
            if (b2 != null && repo.findByRoom("R1").size() == 2) {
                System.out.println("PASS 18: book(граничное касание 11:00-12:00 после 10:00-11:00) -> OK (R4)");
                pass++;
            } else {
                System.out.println("FAIL 18: граничное касание не создало бронирование");
            }
        } catch (Exception e) {
            System.out.println("FAIL 18: " + e.getMessage());
        }

        // 19. Вариант 4 (Часть А): бронирование ровно 09:00-09:20 допустимо
        try {
            BookingService service = new BookingService(new BookingRepository());
            Booking b = service.book("V1", "R1",
                    LocalDateTime.parse("2026-10-01T09:00"),
                    LocalDateTime.parse("2026-10-01T09:20"),
                    FIXED_NOW);
            if (b != null && b.duration().toMinutes() == 20) {
                System.out.println("PASS 19: Вариант 4 (Часть А): 09:00-09:20 (ровно 20 мин) -> OK");
                pass++;
            } else {
                System.out.println("FAIL 19: 09:00-09:20 отклонено");
            }
        } catch (Exception e) {
            System.out.println("FAIL 19: " + e.getMessage());
        }

        // 20. Вариант 4 (Часть А): бронирование 09:00-09:19 отклоняется с точным сообщением
        try {
            BookingService service = new BookingService(new BookingRepository());
            service.book("V2", "R1",
                    LocalDateTime.parse("2026-10-01T09:00"),
                    LocalDateTime.parse("2026-10-01T09:19"),
                    FIXED_NOW);
            System.out.println("FAIL 20: 09:00-09:19 должно быть отклонено");
        } catch (IllegalArgumentException e) {
            String expectedMsg = "R2: duration must be between 20 minutes and 8 hours";
            if (expectedMsg.equals(e.getMessage())) {
                System.out.println("PASS 20: Вариант 4 (Часть А): 09:00-09:19 -> IAE (\"" + e.getMessage() + "\")");
                pass++;
            } else {
                System.out.println("FAIL 20: неверное сообщение: " + e.getMessage());
            }
        }

        // 21. Вариант 4 (Часть Б): addFreeSlots исключает занятые интервалы с шагом 4 часа
        try {
            BookingRepository repo = new BookingRepository();
            BookingService service = new BookingService(repo);
            service.book("B1", "R1",
                    LocalDateTime.parse("2026-10-01T08:00"),
                    LocalDateTime.parse("2026-10-01T12:00"), FIXED_NOW);
            service.book("B2", "R1",
                    LocalDateTime.parse("2026-10-01T16:30"),
                    LocalDateTime.parse("2026-10-01T17:30"), FIXED_NOW);

            List<String> slots = service.addFreeSlots("R1", LocalDate.of(2026, 10, 1), Duration.ofHours(4));
            // 6 слотов по 4 часа: 00:00–04:00 (свободен), 04:00–08:00 (свободен),
            // 08:00–12:00 (занят B1), 12:00–16:00 (свободен), 16:00–20:00 (занят B2), 20:00–00:00 (свободен)
            if (slots.size() == 4
                    && slots.contains("00:00–04:00")
                    && slots.contains("04:00–08:00")
                    && slots.contains("12:00–16:00")
                    && slots.contains("20:00–00:00")
                    && !slots.contains("08:00–12:00")
                    && !slots.contains("16:00–20:00")) {
                System.out.println("PASS 21: Вариант 4 (Часть Б): addFreeSlots(R1, step=4h) -> " + slots);
                pass++;
            } else {
                System.out.println("FAIL 21: получено " + slots);
            }
        } catch (Exception e) {
            System.out.println("FAIL 21: " + e.getMessage());
        }

        // 22. Вариант 4 (Часть Б): addFreeSlots для свободной комнаты возвращает все слоты дня
        try {
            BookingService service = new BookingService(new BookingRepository());
            List<String> slots = service.addFreeSlots("R99", LocalDate.of(2026, 10, 1), Duration.ofHours(6));
            if (slots.size() == 4
                    && "00:00–06:00".equals(slots.get(0))
                    && "18:00–00:00".equals(slots.get(3))) {
                System.out.println("PASS 22: Вариант 4 (Часть Б): addFreeSlots для свободной комнаты (step=6h) -> 4 слота: " + slots);
                pass++;
            } else {
                System.out.println("FAIL 22: получено " + slots);
            }
        } catch (Exception e) {
            System.out.println("FAIL 22: " + e.getMessage());
        }

        System.out.println("--------------------------------------------------");
        System.out.printf("Итог Unit-тестов: %d / %d PASS%n", pass, totalTests);
        System.out.println("--------------------------------------------------\n");

        runDataDrivenTests();
    }

    private static void runDataDrivenTests() {
        System.out.println("=== РЕЖИМ 2: Data-Driven тестирование (data/sample.csv) ===");
        String[] candidatePaths = {
            "data/sample.csv",
            "starter_project/data/sample.csv",
            "practice_13/starter_project/data/sample.csv",
            "practice_13/data/sample.csv",
            "../data/sample.csv"
        };

        Path file = null;
        for (String p : candidatePaths) {
            Path candidate = Path.of(p);
            if (Files.exists(candidate)) {
                file = candidate;
                break;
            }
        }

        if (file == null) {
            System.out.println("FAIL: Файл data/sample.csv не найден.");
            return;
        }

        processCsvFile(file, true);
    }

    private static void processCsvFile(Path file, boolean checkExpected) {
        if (!Files.exists(file) || !Files.isRegularFile(file)) {
            System.out.println("Ошибка: файл не найден -> " + file);
            return;
        }

        BookingRepository repo = new BookingRepository();
        BookingService service = new BookingService(repo);

        int passed = 0;
        int total = 0;
        int createdCount = 0;
        int failedCount = 0;

        try {
            List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
            for (int i = 0; i < lines.size(); i++) {
                int lineNumber = i + 1;
                String line = lines.get(i).trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                if (lineNumber == 1 && line.startsWith("room;start;end")) {
                    continue;
                }

                String[] parts = line.split(";", -1);
                if (parts.length < 3) {
                    System.out.printf("FAIL строка %d: неверный формат (меньше 3 полей): %s%n", lineNumber, line);
                    continue;
                }

                String room = parts[0].trim();
                String startStr = parts[1].trim();
                String endStr = parts[2].trim();
                String expected = (parts.length >= 4) ? parts[3].trim() : "";

                total++;
                String bookingId = "B-" + String.format("%02d", total);

                String actualStatus;
                String info;
                try {
                    LocalDateTime start = LocalDateTime.parse(startStr);
                    LocalDateTime end = LocalDateTime.parse(endStr);
                    Booking created = service.book(bookingId, room, start, end, FIXED_NOW);
                    actualStatus = "OK";
                    createdCount++;
                    info = "создано " + created.id() + " (" + created.duration().toMinutes() + " мин)";
                } catch (DateTimeParseException e) {
                    actualStatus = "FAIL";
                    failedCount++;
                    info = "некорректная дата: " + e.getMessage();
                } catch (IllegalArgumentException e) {
                    actualStatus = "FAIL";
                    failedCount++;
                    info = e.getMessage();
                }

                if (checkExpected && !expected.isEmpty()) {
                    if (expected.equals(actualStatus)) {
                        System.out.printf("PASS data/%02d: %s %s..%s -> %s (%s)%n",
                                total, room, startStr, endStr, actualStatus, info);
                        passed++;
                    } else {
                        System.out.printf("FAIL data/%02d: %s %s..%s -> %s, ожидалось %s (%s)%n",
                                total, room, startStr, endStr, actualStatus, expected, info);
                    }
                } else {
                    System.out.printf("Строка %02d: %s %s..%s -> %s (%s)%n",
                            total, room, startStr, endStr, actualStatus, info);
                }
            }
        } catch (IOException e) {
            System.out.println("Ошибка чтения файла: " + e.getMessage());
            return;
        }

        System.out.println("--------------------------------------------------");
        System.out.printf("Сводка: создано=%d, отклонено=%d%n", createdCount, failedCount);
        System.out.printf("  addFreeSlots(R1, 2026-10-01, 4h) = %s%n",
                service.addFreeSlots("R1", LocalDate.of(2026, 10, 1), Duration.ofHours(4)));
        System.out.printf("  addFreeSlots(R2, 2026-10-01, 4h) = %s%n",
                service.addFreeSlots("R2", LocalDate.of(2026, 10, 1), Duration.ofHours(4)));
        if (checkExpected) {
            System.out.println("--------------------------------------------------");
            System.out.printf("Итог Data-Driven: %d / %d PASS%n", passed, total);
        }
        System.out.println("--------------------------------------------------\n");
    }

    private static void runInteractiveMode() {
        Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8);

        System.out.println("==================================================");
        System.out.println("   ИНТЕРАКТИВНЫЙ РЕЖИМ БРОНИРОВАНИЯ (ПР13)");
        System.out.println("   Вариант 4 (ЭФБО-12-25, Аниканов Никита)");
        System.out.println("   Введите путь к CSV-файлу (например, data/sample.csv)");
        System.out.println("   Для выхода введите 'exit'");
        System.out.println("==================================================");

        while (true) {
            System.out.print("\nПуть к CSV-файлу > ");
            if (!scanner.hasNextLine()) {
                break;
            }
            String input = scanner.nextLine().trim();
            if (input.startsWith("\uFEFF")) {
                input = input.substring(1).trim();
            }
            if (input.isEmpty() || "exit".equalsIgnoreCase(input) || "quit".equalsIgnoreCase(input)) {
                System.out.println("Завершение интерактивного режима.");
                break;
            }
            processCsvFile(Path.of(input), false);
        }
    }
}
