package ru.edu.pr05;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Класс заявки на командировку.
 * Управляет жизненным циклом заявки через доменные методы по правилам R1–R10.
 * Реализует инварианты Варианта 4 (R2: даты командировки должны быть в будущем).
 */
public class BusinessTrip {

    // Поля объявлены private (инкапсуляция R10)
    // final гарантирует иммутабельность идентификатора и дат после создания объекта
    private final String id;
    private final LocalDate start;
    private final LocalDate end;
    private TripStatus status = TripStatus.DRAFT;
    private String rejectionReason;

    /**
     * Конструктор с проверкой инвариантов R1, R2 и требований Варианта 4.
     */
    public BusinessTrip(String id, LocalDate start, LocalDate end) {
        // R1: id не null и не blank
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("id is null or blank");
        }

        // R2: start и end не null, start <= end
        if (start == null || end == null || start.isAfter(end)) {
            throw new IllegalArgumentException("start must be <= end");
        }

        // Вариант 4 (Часть А): start и end должны быть строго в будущем (после today)
        LocalDate today = LocalDate.now();
        if (!start.isAfter(today) || !end.isAfter(today)) {
            throw new IllegalArgumentException("start and end must be in the future (after today)");
        }

        this.id = id;
        this.start = start;
        this.end = end;
    }

    /**
     * Переход DRAFT → SUBMITTED (R3, R4).
     */
    public void submit() {
        if (status != TripStatus.DRAFT) {
            throw new IllegalStateException("Ошибка перехода: " + status + " → SUBMITTED недопустим");
        }
        this.status = TripStatus.SUBMITTED;
    }

    /**
     * Переход SUBMITTED → APPROVED (R5).
     */
    public void approve() {
        if (status != TripStatus.SUBMITTED) {
            throw new IllegalStateException("Ошибка перехода: " + status + " → APPROVED недопустим");
        }
        this.status = TripStatus.APPROVED;
    }

    /**
     * Переход SUBMITTED → REJECTED с указанием причины (R5, R6).
     */
    public void reject(String reason) {
        if (status != TripStatus.SUBMITTED) {
            throw new IllegalStateException("Ошибка перехода: " + status + " → REJECTED недопустим");
        }
        if (reason == null || reason.length() < 10) {
            int len = (reason == null) ? 0 : reason.length();
            throw new IllegalArgumentException("rejectionReason must be at least 10 characters, got " + len);
        }
        this.rejectionReason = reason;
        this.status = TripStatus.REJECTED;
    }

    /**
     * Переход из DRAFT, SUBMITTED или APPROVED в CANCELLED (R7).
     * Запрещён из REJECTED, COMPLETED и CANCELLED.
     */
    public void cancel() {
        if (status == TripStatus.REJECTED || status == TripStatus.COMPLETED || status == TripStatus.CANCELLED) {
            throw new IllegalStateException("Ошибка перехода: " + status + " → CANCELLED недопустим");
        }
        this.status = TripStatus.CANCELLED;
    }

    /**
     * Переход APPROVED → COMPLETED с проверкой даты завершения (R8, R9).
     */
    public void complete(LocalDate today) {
        if (status != TripStatus.APPROVED) {
            throw new IllegalStateException("Ошибка перехода: " + status + " → COMPLETED недопустим");
        }
        if (today == null || today.isBefore(end)) {
            throw new IllegalStateException("complete возможен только после " + end);
        }
        this.status = TripStatus.COMPLETED;
    }

    /**
     * Перегрузка complete с использованием текущей даты (LocalDate.now()).
     */
    public void complete() {
        complete(LocalDate.now());
    }

    /**
     * Вариант 4 (Часть Б):
     * addIsValidDateRange(BusinessTrip trip) → boolean
     * Возвращает true, если start <= end И start.isAfter(LocalDate.now()).
     */
    public boolean addIsValidDateRange() {
        return addIsValidDateRange(this);
    }

    public static boolean addIsValidDateRange(BusinessTrip trip) {
        if (trip == null || trip.start == null || trip.end == null) {
            return false;
        }
        return !trip.start.isAfter(trip.end) && trip.start.isAfter(LocalDate.now());
    }

    // Геттеры (без setter для status – инкапсуляция R10)
    public String getId() {
        return id;
    }

    public LocalDate getStart() {
        return start;
    }

    public LocalDate getEnd() {
        return end;
    }

    public TripStatus getStatus() {
        return status;
    }

    public String getRejectionReason() {
        return rejectionReason;
    }

    @Override
    public String toString() {
        return "BusinessTrip{" +
                "id='" + id + '\'' +
                ", start=" + start +
                ", end=" + end +
                ", status=" + status +
                (rejectionReason != null ? ", rejectionReason='" + rejectionReason + '\'' : "") +
                '}';
    }
}
