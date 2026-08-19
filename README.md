# KillEvent

Paper plugin for one global kill event with a target, timer, reward and BossBar.

## Commands

```text
/killevent start <player> <points|"console command"> <duration>
/killevent randomstart <points|"console command"> <duration>
/killevent add <duration>
/killevent stop
/killevent reload
/killevent events [page]
/killevent help
```

Duration format: `30с`, `1м`, `2ч`, `1д`.

## Rewards

```text
/killevent start JavaRoot 100 5м
/killevent start JavaRoot "lp user %winner% parent add owner" 5м
```

`100` gives 100 PlayerPoints. The second command adds the `owner` group through LuckPerms.

## Permissions

```text
killevent.admin
killevent.events
killevent.bypass
killevent.random.exclude
```

## Requirements

Paper `1.16.5–26.2`.

Tested on Paper `1.16.5` and Paper `26.2`.

Optional hooks: LuckPerms, PlayerPoints, PlaceholderAPI.

<details>
<summary>Configuration files</summary>

- `plugins/KillEvent/config.yml`
- `plugins/KillEvent/locale/message_ru.yml`
- `plugins/KillEvent/locale/message_en.yml`

Set `locale: ru` or `locale: en` in `config.yml`.

</details>

## Build

```text
gradlew clean build
```
