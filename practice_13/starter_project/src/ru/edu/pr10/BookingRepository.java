package ru.edu.pr10;

import java.util.ArrayList;
import java.util.List;

/**
 * Хранилище бронирований в памяти.
 */
public class BookingRepository {

    private final List<Booking> data = new ArrayList<>();

    public void save(Booking b) {
        data.add(b);
    }

    public List<Booking> findByRoom(String r) {
        List<Booking> result = new ArrayList<>();
        for (Booking b : data) {
            if (b.roomId().equals(r)) {
                result.add(b);
            }
        }
        return List.copyOf(result);
    }
}
