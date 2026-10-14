package ru.edu.pr02;

public class TimesheetAnalyzer {

    private static final int REQUIRED_DAYS = 5;
    private static final int MAX_DAILY_HOURS = 16;
    private static final int STANDARD_DAILY_HOURS = 8;
    private static final int STANDARD_WEEKLY_HOURS = 40;

    public static int[] parseHours(String line) {
        if (line == null) {
            throw new IllegalArgumentException("Ошибка: структура ожидалось 5 значений, получено 0");
        }

        String[] parts = line.split(";", -1);
        if (parts.length != REQUIRED_DAYS) {
            throw new IllegalArgumentException("Ошибка: структура ожидалось 5 значений, получено " + parts.length);
        }

        int[] result = new int[REQUIRED_DAYS];
        for (int i = 0; i < REQUIRED_DAYS; i++) {
            String part = parts[i];
            
            if (!part.matches("^(0|[1-9][0-9]*)$")) {
                throw new IllegalArgumentException("Ошибка: позиция " + (i + 1) + " значение \"" + part + "\" не является целым числом");
            }

            int hours;
            try {
                hours = Integer.parseInt(part);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Ошибка: позиция " + (i + 1) + " значение \"" + part + "\" не является целым числом");
            }

            if (hours < 0 || hours > MAX_DAILY_HOURS) {
                throw new IllegalArgumentException("Ошибка: позиция " + (i + 1) + " значение " + hours + " вне диапазона [0, 16]");
            }

            result[i] = hours;
        }

        return result;
    }

    public static int total(int[] hours) {
        validateArray(hours);
        int sum = 0;
        for (int h : hours) {
            if (h > 0) {
                sum += h;
            }
        }
        return sum;
    }

    public static double average(int[] hours) {
        validateArray(hours);
        double avg = (double) total(hours) / REQUIRED_DAYS;
        return Math.round(avg * 100.0) / 100.0;
    }

    public static int overtimeDays(int[] hours) {
        validateArray(hours);
        int count = 0;
        for (int h : hours) {
            if (h > STANDARD_DAILY_HOURS) {
                count++;
            }
        }
        return count;
    }

    public static int weeklyOvertime(int[] hours) {
        validateArray(hours);
        return Math.max(0, total(hours) - STANDARD_WEEKLY_HOURS);
    }
    public static int addWorkingDaysCount(int[] hours) {
        validateArray(hours);
        int count = 0;
        for (int h : hours) {
            if (h > 0) {
                count++;
            }
        }
        return count;
    }

    private static void validateArray(int[] hours) {
        if (hours == null) {
            throw new IllegalArgumentException("hours is null");
        }
        if (hours.length != REQUIRED_DAYS) {
            throw new IllegalArgumentException("hours length must be 5, got " + hours.length);
        }
    }
}