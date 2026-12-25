# UniPrint

Учебное приложение для расчёта стоимости печати и сохранения заявок. В [отчёте](REPORT.md) приведены схемы архитектуры, реестр проблем, результаты 23 проверок и разбор карточки D.

## Запуск

Нужны JDK 17 или новее и Maven 3.9+. При первой сборке потребуется доступ к Maven Central. Из корня проекта выполните

```bash
mvn clean package
java -cp target/classes ru.uniprint.Main
```

Каждый запуск добавляет две демонстрационные заявки в `orders.csv` и выводит всю историю. Чтобы проверить работу на отдельном файле, выполните два раза

```bash
java -cp target/classes ru.uniprint.Main target/demo.csv
```

Каталог для файла должен существовать. Команда `mvn clean` удаляет содержимое `target`, в том числе демонстрационный файл.

## Правила и ошибки

- BW стоит 5 ₽ за страницу, COLOR — 15 ₽. Допустимо от 1 до 500 страниц.
- STUDENT получает скидку 10% на печать, STAFF оплачивает её полностью. Срочность добавляет 100 ₽, доставка — 200 ₽ за заявку.
- `submit(type, pages, customer, urgent, delivery)` возвращает `OK:сумма` после сохранения. Для неверных параметров метод выбрасывает `IllegalArgumentException` до записи. Ошибка записи в файл приводит к `UncheckedIOException`.
- Main использует файловое хранилище. Конструктор `new PrintService()` создаёт отдельную историю в памяти для изолированных запусков. Два сервиса, явно подключённые к одному файлу, видят общие записи.

## Как воспроизвести ошибку скидки

Выполните из корня клонированного репозитория. Git развернёт [версию до исправлений](https://github.com/pH0404/UniPrint/tree/8fbc23b5c281fb1efb01f8bf0f1ad0ac1fa3cab2) в соседнем каталоге.

```bash
git worktree add --detach ../uniprint-before 8fbc23b
mvn -f ../uniprint-before/pom.xml -Dtest=PrintServiceTest#urgentColorForStudent test
```

Ожидаемое падение показывает 225 ₽ вместо 235 ₽. В текущей версии та же проверка и весь набор проходят.

```bash
mvn -Dtest=PrintServiceTest#urgentColorForStudent test
mvn clean test
```

[Исходники](src/main/java/ru/uniprint) · [Тесты JUnit](src/test/java/ru/uniprint) · [Протокол до](reports/before.txt) · [Протокол после](reports/after.txt)
