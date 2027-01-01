# KonFotor (eo. Konzola Fotoredaktilo) <br> — Консольный Редактор Фотографий


Утилита на Scala 3 для обработки изображений по JSON-конфигу.

Читает PNG/JPEG/GIF, применяет цепочку преобразований и сохраняет результат.

## Структура проекта

```
.
├── data/             # папка для входных/выходных данных для удобства
│   ├── input.jpg
│   └── config.json
└── src/              # исходный код
    └── Main.scala
    ...
```

## Требования

- Scala 3.10.1+
- JDK 17+
- Scala CLI 1.19.0+ (`cs install scala-cli`)

## Запуск

Из корня проекта:
```bash
scala-cli run .
```

Без аргументов конфиг ищется в `data/config.json`.

С явным путём:
```bash
scala-cli run . -- path/to/config.json
```

## Конфиг `config.json`

Пример:
```json
{
  "input_path": "input.jpg",
  "output_path": "output.jpg",
  "output_compression": 85,
  "output_progressive": true,
  "allow_rewrite": true,
  "composition": [
    {
        "action": "resize",
        "params": { "width": 800, "resize_method": "lanczos3" }
    },
    {
        "action": "brightness",
        "params": { "factor": 1.2 }
    },
    {
        "action": "grayscale",
        "params": { "grayscale_method": "average" }
    }
  ]
}
```

### Поля верхнего уровня

| Поле | Тип | По умолчанию | Описание |
|---|---|---|---|
| `input_path` | string | обязательно | Путь к исходному изображению. Относительный — от директории конфига. |
| `output_path` | string | обязательно | Путь к результату. Расширение задаёт формат: `png`, `jpg`/`jpeg`, `gif`. |
| `output_compression` | int | `85` | Сжатие. JPEG: 1..100. PNG: 1..9 (>=9 — максимум). |
| `output_progressive` | bool | `true` | Progressive для JPEG/GIF. |
| `allow_rewrite` | bool | `false` | Разрешить перезапись существующего файла. |
| `composition` | array | `[]` | Список действий. Применяются по порядку. |

### Действия

#### `resize`
```json
{
    "action": "resize",
    "params": { "width": 800, "resize_method": "bicubic" }
}
```

| Параметр | Тип | Описание |
|---|---|---|
| `width` | int | Новая ширина. |
| `height` | int | Новая высота. |
| `scale_factor` | double | Множитель (0.5 = вдвое меньше). |
| `resize_method` | string | `fastscale`, `lanczos3`, `bspline`, `bilinear` (дефолт), `bicubic`, `progressive`. |

Задаётся либо `scale_factor`, либо `width`/`height` (одно или оба).

#### `brightness`

```json
{
    "action": "brightness",
    "params": { "factor": 1.2 }
}
```

#### `grayscale`

```json
{
    "action": "grayscale",
    "params": { "grayscale_method": "luma" }
}
```

| Метод | Формула |
|---|---|
| `average` | `(R + G + B) / 3` |
| `luma` (дефолт) | `0.2126 * R + 0.7152 * G + 0.0722 * B` (Rec. 709) |
| `weighted` | `0.299 * R + 0.587 * G + 0.114 * B` (Rec. 601) |

## Коды возврата

| Код | Значение |
|---|---|
| 0 | Успех |
| 2 | Неверные аргументы CLI |
| 3 | Ошибка конфига (JSON, валидация, неизвестное действие) |
| 4 | Ошибка инициализации (нет входного файла, выходной папки и т.п.) |
| 6 | Ошибка ввода-вывода |
| 1 | Прочие ошибки |

## Заметки

- Относительные пути в конфиге разрешаются от директории конфига.
- Выходная директория должна существовать.
- Формат результата определяется расширением `output_path`.
