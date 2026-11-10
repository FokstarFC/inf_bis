package ru.edu.pr05;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Сервисный слой для работы с заявками на командировки.
 * Отвечает за хранение, создание и поиск заявок по статусу.
 */
public class BusinessTripService {

    // Внутреннее хранилище заявок
    private final List<BusinessTrip> trips = new ArrayList<>();

    /**
     * Создаёт новую заявку на командировку и сохраняет её в список.
     */
    public BusinessTrip create(String id, LocalDate start, LocalDate end) {
        BusinessTrip trip = new BusinessTrip(id, start, end);
        trips.add(trip);
        return trip;
    }

    /**
     * Возвращает неизменяемый список заявок с указанным статусом.
     */
    public List<BusinessTrip> findByStatus(TripStatus status) {
        List<BusinessTrip> result = new ArrayList<>();
        for (BusinessTrip trip : trips) {
            if (trip.getStatus() == status) {
                result.add(trip);
            }
        }
        return List.copyOf(result);
    }

    /**
     * Возвращает неизменяемый список всех заявок.
     */
    public List<BusinessTrip> getAllTrips() {
        return List.copyOf(trips);
    }

    /**
     * Вариант 4 (Часть Б):
     * addIsValidDateRange(BusinessTrip trip) → boolean
     * Проверяет корректность диапазона дат для переданной заявки.
     */
    public boolean addIsValidDateRange(BusinessTrip trip) {
        return BusinessTrip.addIsValidDateRange(trip);
    }
}
