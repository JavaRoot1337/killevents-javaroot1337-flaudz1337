# KillEvent

Плагин для одного глобального ивента на убийство выбранной цели.

## Команды

```text
/killevent start <игрок> <points|"console command"> <время>
/killevent randomstart <points|"console command"> <время>
/killevent add <время>
/killevent stop
/killevent reload
/killevent events [страница]
/killevent help
```

Формат времени: `30с`, `1м`, `2ч`, `1д`.

## Награды

```text
/killevent start JavaRoot 100 5м
/killevent start JavaRoot "lp user %winner% parent add owner" 5м
```

`100` — 100 PlayerPoints. Вторая команда добавляет победителю группу `owner` через LuckPerms.

## Permissions

```text
killevent.admin
killevent.events
killevent.bypass
killevent.random.exclude
```

## Зависимости

Paper `1.16.5–26.2`.

Плагин протестирован на версиях: Paper `1.16.5` и Paper `26.2`.

Дополнительные интеграции: LuckPerms, PlayerPoints, PlaceholderAPI.

<details>
<summary>Файлы конфигурации</summary>

- `plugins/KillEvent/config.yml`
- `plugins/KillEvent/locale/message_ru.yml`
- `plugins/KillEvent/locale/message_en.yml`

В `config.yml` укажи `locale: ru` или `locale: en`.

</details>

## Сборка

```text
gradlew clean build
```
