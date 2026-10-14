package ru.edu.pr01;

import java.util.Locale;
import java.util.Scanner;

public class OrderCalculator {

    private static final int MIN_QUANTITY = 1;
    private static final int MAX_QUANTITY = 10000;
    
    private static final double MIN_PRICE = 0.01;
    private static final double MAX_PRICE = 5000000.0;
    
    private static final double MIN_DISCOUNT = 0.0;
    private static final double MAX_DISCOUNT = 30.0;
    
    private static final double VAT_RATE = 20.0;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        scanner.useLocale(Locale.US);

        System.out.println("=== Расчет стоимости заказа ===");
        System.out.print("Введите количество единиц товара: ");
        if (!scanner.hasNextInt()) {
            System.out.println("Ошибка: Количество должно быть целым числом.");
            return;
        }
        int quantity = scanner.nextInt();

        System.out.print("Введите цену за единицу товара (руб.): ");
        if (!scanner.hasNextDouble()) {
            System.out.println("Ошибка: Цена должна быть числом.");
            return;
        }
        double price = scanner.nextDouble();

        System.out.print("Введите базовый процент скидки (0-30%): ");
        if (!scanner.hasNextDouble()) {
            System.out.println("Ошибка: Процент скидки должен быть числом.");
            return;
        }
        double inputDiscount = scanner.nextDouble();

        if (!isValid(quantity, price, inputDiscount)) {
            System.out.println("Ошибка: Введенные данные выходят за допустимые диапазоны!");
            return;
        }

        double baseSum = calculateBase(quantity, price);
        double actualDiscountPercent = determineDiscountPercent(baseSum, inputDiscount);
        double discountAmount = calculateDiscountAmount(baseSum, actualDiscountPercent);
        double sumAfterDiscount = baseSum - discountAmount;
        double vatAmount = calculateVat(sumAfterDiscount, VAT_RATE);
        double totalSum = calculateTotal(quantity, price, actualDiscountPercent, VAT_RATE);

        System.out.println("\n--- Результаты расчета ---");
        System.out.printf(Locale.US, "Базовая стоимость:        %.2f руб.%n", baseSum);
        System.out.printf(Locale.US, "Примененная скидка (%.1f%%): %.2f руб.%n", actualDiscountPercent, discountAmount);
        System.out.printf(Locale.US, "Стоимость со скидкой:     %.2f руб.%n", sumAfterDiscount);
        System.out.printf(Locale.US, "НДС (%.1f%%):              %.2f руб.%n", VAT_RATE, vatAmount);
        System.out.printf(Locale.US, "Итоговая сумма к оплате:   %.2f руб.%n", totalSum);
    }

    public static boolean isValid(int quantity, double price, double discount) {
        if (quantity < MIN_QUANTITY || quantity > MAX_QUANTITY) return false;
        if (price < MIN_PRICE || price > MAX_PRICE) return false;
        if (discount < MIN_DISCOUNT || discount > MAX_DISCOUNT) return false;
        return true;
    }

    public static double calculateBase(int quantity, double price) {
        return quantity * price;
    }

    public static double determineDiscountPercent(double baseSum, double defaultDiscount) {
        if (baseSum < 50000.0) {
            return 15.0;
        } else if (baseSum <= 100000.0) {
            return 20.0;
        } else {
            return 25.0;
        }
    }

    public static double calculateDiscountAmount(double baseSum, double discountPercent) {
        return baseSum * (discountPercent / 100.0);
    }

    public static double calculateVat(double sumAfterDiscount, double vatRate) {
        return sumAfterDiscount * (vatRate / 100.0);
    }

    public static double calculateTotal(int quantity, double price, double discountPercent, double vatRate) {
        double base = calculateBase(quantity, price);
        double afterDiscount = base - calculateDiscountAmount(base, discountPercent);
        return afterDiscount + calculateVat(afterDiscount, vatRate);
    }
}