# angle-set

**Версия 2.0.0** · Minecraft 26.2 (Fabric)

[Русский](#русский) · [English](#english)

---

## Русский

Клиентский мод для **Minecraft 26.2 (Fabric)**: меню быстрого наведения камеры на сохранённые
углы (yaw/pitch). Сделан для трюков со **stasis-камерой** и перл-телепортом.

### Зачем это нужно

Чтобы трюк сработал, взгляд нужно выставить точно и в нужный момент. Руками это делается долго
и неточно, особенно когда угол нестандартный. Мод позволяет сохранить угол один раз и потом
наводиться на него одной клавишей.

### Механика трюка

1. Бриз выпускает заряд в голема.
2. Zero-tick поршень останавливает снаряд.
3. Вода перенаправляет заряд в камеру.
4. В камере прыгает стрела игрока.
5. Стрела попадает в заряд и отбивает его **в сторону взгляда игрока в этот момент**.
6. Заряд летит в мишень, игрока телепортирует эндер-жемчугом.

Ключевой момент — пункт 5: заряд уходит именно туда, куда смотрит игрок. Поэтому угол взгляда
и должен быть выверен заранее.

### Последовательность наведения

1. Камера доворачивается на угол записи.
2. Пауза (по умолчанию 3 секунды).
3. Камера принудительно смотрит вверх — вторая мишень. Это защита от ложных срабатываний.

### Возможности

- Список записей: строка = название + углы + кнопка наводки
- Поля правки раскрываются по клику прямо в строке
- **Взять текущий угол** — подставить текущее направление взгляда в запись
- **Перетаскивание** записей за ручку слева — свой порядок
- **Хоткеи 1–9** — наводка без открытия меню
- **Индикатор отсчёта** под прицелом: таймер, полоса прогресса, разные цвета для фаз
- **Глобальные настройки** отдельным экраном
- Индивидуальная длительность наводки у каждой записи
- Отмена наводки, если игрок сам двинул мышью
- Панель меню подстраивается под число записей

### Управление

| Действие | Клавиша |
|---|---|
| Открыть меню | **K** |
| Наводка по записи 1–9 | **Alt + 1…9** (модификатор меняется в настройках) |
| Раскрыть/свернуть поля правки | клик по строке или по стрелке |
| Изменить порядок | перетаскивание за ручку слева |
| Настройки | кнопка «Настройки» в шапке меню |

### Настройки

| Параметр | По умолчанию | Что делает |
|---|---|---|
| Длительность наводки, мс | 1000 | Длительность плавного доворота по умолчанию |
| Пауза перед взглядом вверх, мс | 3000 | Сколько ждать после доворота |
| Плавное наведение | Вкл | Выключить — доворот происходит мгновенно |
| Смотреть вверх после паузы | Вкл | Принудительный взгляд вверх |
| Угол взгляда вверх | −90.0 | Значение pitch для взгляда вверх |
| Показывать отсчёт | Вкл | Индикатор под прицелом |
| Смещение отсчёта по X / Y | 0 / 18 | Положение индикатора от центра экрана |
| Хоткеи 1–9 | Вкл | Быстрая наводка с клавиатуры |
| Модификатор хоткеев | Alt | Без модификатора / Alt / Ctrl / Shift |
| Отмена при движении мыши | Вкл | Наводка прерывается при ручном повороте |

Индивидуальная длительность задаётся у каждой записи: **пустое поле = глобальное значение**.
Если поставить `0`, доворот будет мгновенным.

### Схема стазис-камеры

Готовая постройка лежит в [`docs/Stasis-Chamber-V1.01-VANILA-FABRIC.litematic`](docs/Stasis-Chamber-V1.01-VANILA-FABRIC.litematic).
Формат `.litematic` — это [Litematica](https://www.curseforge.com/minecraft/mc-mods/litematica).
Версия: V1.01, VANILA, FABRIC.

Зеркало (Mega): https://mega.nz/file/u7QwTJZC#hYclE2gyUYSnSSKNvUShJ4dkaRkFeSsP6hA9WBsd02g

### Файлы конфигурации

- `config/angle-set-records.json` — записи углов
- `config/angle-set-settings.json` — глобальные настройки

### Сборка

```bash
./gradlew build
```

Готовый мод появится в `build/libs/angle-set-<версия>.jar`.

### Лицензия

MIT

---

## English

A client-side **Minecraft 26.2 (Fabric)** mod: a menu for quickly aiming the camera at saved
angles (yaw/pitch). Built for **stasis chamber** tricks and pearl teleporting.

### Why it exists

For the trick to work, your view direction must be set precisely and at the right moment.
Doing that by hand is slow and imprecise, especially with unusual angles. This mod lets you
save an angle once and then aim at it with a single key.

### How the trick works

1. A breeze shoots a charge at an iron golem.
2. A zero-tick piston stops the projectile.
3. Water redirects the charge into the chamber.
4. An arrow fired by the player keeps bouncing inside the chamber.
5. The arrow hits the charge and deflects it **in the direction the player is looking at that moment**.
6. The charge flies into the target, and an ender pearl teleports the player.

Step 5 is the critical part: the charge goes exactly where the player is looking. That is why
the view angle has to be prepared in advance.

### Aiming sequence

1. The camera rotates to the saved angle.
2. A pause (3 seconds by default).
3. The camera is forced to look straight up — a second target. This guards against false triggers.

### Features

- Record list: each row is a name + angles + an aim button
- Edit fields expand inline on click
- **Take current angle** — fill a record from your current view direction
- **Drag & drop** records by the handle on the left to reorder them
- **Hotkeys 1–9** — aim without opening the menu
- **Countdown indicator** under the crosshair: timer, progress bar, colour-coded phases
- **Global settings** on a separate screen
- Per-record aim duration
- Aim is cancelled if the player moves the mouse
- The menu panel sizes itself to the number of records

### Controls

| Action | Key |
|---|---|
| Open menu | **K** |
| Aim at record 1–9 | **Alt + 1…9** (modifier is configurable) |
| Expand/collapse edit fields | click the row or the arrow |
| Reorder | drag by the handle on the left |
| Settings | the "Settings" button in the menu header |

### Settings

| Option | Default | Description |
|---|---|---|
| Aim duration, ms | 1000 | Default duration of the smooth rotation |
| Pause before looking up, ms | 3000 | Wait time after the rotation |
| Smooth aiming | On | Turn off for an instant snap |
| Look up after pause | On | Force the view straight up |
| Look-up pitch | −90.0 | Pitch value used for looking up |
| Show countdown | On | Indicator under the crosshair |
| Countdown offset X / Y | 0 / 18 | Indicator position relative to screen centre |
| Hotkeys 1–9 | On | Keyboard aiming |
| Hotkey modifier | Alt | None / Alt / Ctrl / Shift |
| Cancel on mouse move | On | Abort aiming when the player turns manually |

Each record can override the duration: **an empty field means the global value**.
Setting it to `0` makes the rotation instant.

### Stasis chamber schematic

The ready-made build is in [`docs/Stasis-Chamber-V1.01-VANILA-FABRIC.litematic`](docs/Stasis-Chamber-V1.01-VANILA-FABRIC.litematic).
`.litematic` is the [Litematica](https://www.curseforge.com/minecraft/mc-mods/litematica) format.
Version: V1.01, VANILA, FABRIC.

Mirror (Mega): https://mega.nz/file/u7QwTJZC#hYclE2gyUYSnSSKNvUShJ4dkaRkFeSsP6hA9WBsd02g

### Config files

- `config/angle-set-records.json` — saved angles
- `config/angle-set-settings.json` — global settings

### Building

```bash
./gradlew build
```

The mod jar will appear in `build/libs/angle-set-<version>.jar`.

### License

MIT
