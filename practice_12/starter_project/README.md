# Практическая работа №12 (модуль pr09) — Аналитика продаж на базе Stream API

- **Студент:** Аниканов Никита (группа ЭФБО-12-25)
- **Вариант:** 4
- **Репозиторий:** https://github.com/FokstarFC/inf_bis

## Индивидуальное задание (Вариант 4)
1. **Часть А:** Порог отбора «очень крупных» сделок в `SalesAnalyticsService.topSales` установлен равным `200000.0` (константа `LARGE_SALE_THRESHOLD`, граница включена: `amount >= 200000`).
2. **Часть Б:** Реализован метод `bestManager(List<Sale> sales) -> Optional<String>`, возвращающий имя менеджера с максимальной суммарной выручкой через `totalsByManager(sales).entrySet().stream().max(...)` и `Optional.empty()` для пустого/`null` списка (R2).

## Запуск
```bat
run_selfcheck.bat
```
или интерактивный режим:
```bat
java -cp out ru.edu.pr09.SelfCheck --interactive
```
