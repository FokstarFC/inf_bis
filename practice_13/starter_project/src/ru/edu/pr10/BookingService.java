package ru.edu.pr10;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Сервис бронирования переговорных комнат (правила R1-R5).
 * Вариант 4:
 * - Часть А: минимальная длительность повышена с 15 до 20 минут (граница 20 мин включена).
 * - Часть Б: добавлен метод addFreeSlots(String room, LocalDate date, Duration step).
 */
public class BookingService {

    /** Минимальная длительность бронирования по Варианту 4 (20 минут). */
    public static final Duration MIN_DURATION = Duration.ofMinutes(20);

    /** Максимальная длительность бронирования (8 часов). */
    public static final Duration MAX_DURATION = Duration.ofHours(8);

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm");

    private final BookingRepository repo;

    public BookingService(BookingRepository r) {
        this.repo = r;
    }

    // Валидация интервала (R1, R2, R5), проверка доступности (R3, R4), сохранение
    public Booking book(String id, String room, LocalDateTime start, LocalDateTime end, LocalDateTime now) {
        if (id == null || id.isBlank() || room == null || room.isBlank()
                || start == null || end == null || now == null) {
            throw new IllegalArgumentException("Параметры бронирования не должны быть пустыми");
        }

        // Правило R1: окончание строго позже начала
        if (!end.isAfter(start)) {
            throw new IllegalArgumentException("R1: end must be after start");
        }

        // Правило R2 (Вариант 4): длительность от 20 минут до 8 часов включительно
        Duration duration = Duration.between(start, end);
        if (duration.compareTo(MIN_DURATION) < 0 || duration.compareTo(MAX_DURATION) > 0) {
            throw new IllegalArgumentException("R2: duration must be between 20 minutes and 8 hours");
        }

        // Правило R5: начало бронирования не может быть в прошлом относительно now
        if (start.isBefore(now)) {
            throw new IllegalArgumentException("R5: booking cannot start in the past");
        }

        // Правило R3 (с учётом R4): проверка доступности комнаты
        if (!isAvailable(room, start, end)) {
            throw new IllegalArgumentException("R3: room is not available");
        }

        Booking booking = new Booking(id, room, start, end);
        repo.save(booking);
        return booking;
    }

    // Проверка доступности комнаты без изменения репозитория
    public boolean isAvailable(String room, LocalDateTime start, LocalDateTime end) {
        List<Booking> existing = repo.findByRoom(room);
        for (Booking b : existing) {
            if (overlaps(b, start, end)) {
                return false;
            }
        }
        return true;
    }

    // Проверка пересечения интервалов одной логической формулой (R3 и R4)
    boolean overlaps(Booking b, LocalDateTime start, LocalDateTime end) {
        return start.isBefore(b.end()) && b.start().isBefore(end);
    }

    /**
     * Вариант 4 (Часть Б): возвращает список свободных временных слотов указанной комнаты
     * за день date с шагом step в формате "HH:mm–HH:mm".
     * Репозиторий только читается и не изменяется.
     */
    public List<String> addFreeSlots(String room, LocalDate date, Duration step) {
        if (room == null || room.isBlank() || date == null
                || step == null || step.isZero() || step.isNegative()) {
            throw new IllegalArgumentException("Некорректные параметры для поиска свободных слотов");
        }

        List<String> freeSlots = new ArrayList<>();
        LocalDateTime cursor = date.atStartOfDay();
        LocalDateTime dayEnd = date.plusDays(1).atStartOfDay();

        while (cursor.isBefore(dayEnd)) {
            LocalDateTime slotEnd = cursor.plus(step);
            if (slotEnd.isAfter(dayEnd)) {
                slotEnd = dayEnd;
            }

            if (isAvailable(room, cursor, slotEnd)) {
                freeSlots.add(cursor.format(TIME_FMT) + "–" + slotEnd.format(TIME_FMT));
            }
            cursor = slotEnd;
        }

        return freeSlots;
    }
}
