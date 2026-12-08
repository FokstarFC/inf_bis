# Практическая работа №11 (модуль pr08) — Импорт CSV, валидация и обработка исключений

- **Студент:** Аниканов Никита (группа ЭФБО-12-25)
- **Вариант:** 4
- **Репозиторий:** https://github.com/FokstarFC/inf_bis

## Индивидуальное задание (Вариант 4)
1. **Часть А:** Добавлено обязательное поле `birthDate` (дата рождения в формате `ГГГГ-ММ-ДД`) в `Client`, `ClientDraft`, `ClientCsvParser` (формат `inn;name;email;birthDate`) и `ClientValidator`.
2. **Часть Б:** В `ClientValidator` реализован метод `addAgeCategory(String birthDate) -> String`, возвращающий `"до 18"`, `"18–65"` или `"старше 65"` на основе текущей даты через `java.time.LocalDate` и `Period.between`.

## Запуск
```bat
run_selfcheck.bat
```
или интерактивный режим:
```bat
java -cp out ru.edu.pr08.SelfCheck --interactive
```
