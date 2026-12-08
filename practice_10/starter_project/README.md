# Практическая работа №10 (модуль pr07) — Интерфейсы, полиморфизм и замена условной логики

- **Студент:** Аниканов Никита (группа ЭФБО-12-25)
- **Вариант:** 4
- **Репозиторий:** https://github.com/FokstarFC/inf_bis

## Индивидуальное задание (Вариант 4)
1. **Часть А:** В правиле R7 (`ExpressPolicy.calculateCost`) базовая минимальная стоимость экспресс-доставки повышена с `1000` до `1500` руб.: `max(1500, distanceKm * 100) + orderAmount * 0.01`. Лимит стандартной доставки R6 остаётся базовым (`weightKg <= 20`).
2. **Часть Б:** В `DeliveryService` реализован метод фильтрации `addExpressOnly(DeliveryService, List<DeliveryRequest>) -> List<DeliveryRequest>` (и метод экземпляра `addExpressOnly(List<DeliveryRequest>)`), возвращающий только запросы, поддерживаемые `ExpressPolicy` (`supports == true`), простым циклом без Stream API.

## Запуск
```bat
run_selfcheck.bat
```
или интерактивный режим:
```bat
java -cp out ru.edu.pr07.SelfCheck --interactive
```
