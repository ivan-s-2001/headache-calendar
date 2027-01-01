# Мои головные боли

[![Android](https://github.com/ivan-s-2001/headache-calendar/actions/workflows/headache-app.yml/badge.svg?branch=main)](https://github.com/ivan-s-2001/headache-calendar/actions/workflows/headache-app.yml)
[![MIT](https://img.shields.io/badge/license-MIT-6B4E9D.svg)](LICENSE.md)

Дневник головной боли для Android на русском языке.

- Нажми на дату — появилась отметка.
- Ещё раз нажми — можно добавить интенсивность от 1 до 10 и заметку либо удалить отметку с подтверждением.
- Календарь с перелистыванием месяцев, счётчик отмеченных дней за месяц и быстрый переход к сегодняшнему дню.
- Всё остаётся на телефоне. Без регистрации, рекламы, сети и разрешения на системный календарь.

**[Скачать проверенный APK (архив GitHub Actions)](https://github.com/ivan-s-2001/headache-calendar/actions/runs/53190593149/artifacts/18421706924)** · [Подробности и сборка](headache-app/README.md)

Для загрузки артефакта GitHub может потребовать вход. В ZIP находятся APK, контрольная сумма SHA-256 и лицензия. Проверка Android 14 на 320 и 390 dp: [три теста на каждую ширину](https://github.com/ivan-s-2001/headache-calendar/actions/runs/53190593149). [Скриншоты](https://github.com/ivan-s-2001/headache-calendar/actions/runs/53191175574/artifacts/18422905167). Артефакты ограничены сроком хранения GitHub Actions; последующие сборки доступны на вкладке Actions.


Приложение использует Android Calendar View из [Kizitonwose Calendar](https://github.com/kizitonwose/Calendar). Настоящий форк сохраняет оригинальную историю, лицензию MIT и библиотеку; новый нативный модуль находится в `headache-app/`. [Документация исходного проекта](UPSTREAM-README.md).

Это личный дневник, не диагностика. Записи в исходники или CI не попадают.

