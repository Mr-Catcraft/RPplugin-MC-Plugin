# RPPlugin

A roleplay plugin for Minecraft servers running Paper, Spigot, or Bukkit 1.16 - 26.3. It adds in-character communication commands for roleplay servers, events, and survival communities.

[![License](https://img.shields.io/badge/license-GPL--3.0-blue)](LICENSE)
[![Version](https://img.shields.io/badge/version-1.1.0-green)]()
[![Platform](https://img.shields.io/badge/platform-Paper%20%7C%20Spigot%20%7C%20Bukkit-lightgrey)]()
[![Minecraft](https://img.shields.io/badge/Minecraft-1.16--26.3-green)]()

## What is it

RPPlugin provides commands for character actions, environmental descriptions, dice rolls, chance-based attempts, quiet whispers, loud yells, and predefined emotes. It is built for server administrators who want to enable immersive roleplay without installing a full roleplay framework.

Messages are delivered to nearby players based on configurable distance, so local chat remains local. Formats and messages are configurable, with English and Russian translations included. Additional languages can be added by copying a message section in `config.yml`.

The plugin has no external dependencies and uses the standard Bukkit command system. Tab completion is available for player names, dice examples, emotes, and `/rp` subcommands, and configuration changes can be applied live with `/rp reload`.

## Features

- Adds `/me`, `/do`, `/try`, `/roll`, `/whisper`, `/yell`, `/emote`, `/rp help`, and `/rp reload`.
- Supports distance-based message delivery. `use_distance` toggles the check, and `message_distance` sets the default range. `/whisper` uses half that distance (`0.5x`), and `/yell` uses twice that distance (`2.0x`).
- Rolls random numbers and dice with simple, range, and dice notation formats. Examples: `/roll 20`, `/roll 5-15`, `/roll d6`, `/roll 2d10`, `/roll 1d20+5`, `/roll 3d6-1`.
- Attempts actions with a configurable success chance through `settings.try_success_chance`. Default is `0.5`.
- Sends whispers and yells with distinct formats and delivery ranges.
- Performs predefined emotes with an optional target. Emotes are defined under `emotes` in `config.yml`.
- Formats every command output through `formats` in `config.yml`, with `&` color code and placeholder support.
- Ships with English and Russian messages under `messages`. Set `language` to `en` or `ru`.
- Provides tab completion for player names, roll examples, emotes, and `/rp` subcommands (`help`, `reload`).
- Supports hot-reloading `config.yml` via `/rp reload`.
- Has no external dependencies.

## Installation

1. Download or build the `RPPlugin-1.1.0.jar` file.
2. Place the JAR in your server's `plugins` folder.
3. Restart the server or load the plugin with a plugin manager.
4. Edit `plugins/RPPlugin/config.yml` to match your server.
5. Run `/rp reload` to apply configuration changes and `/rp help` in game to see available commands.

No additional setup is required. Regular roleplay commands default to all players via `rpplugin.use`, while `/rp reload` defaults to server operators (`rpplugin.reload`).

## Usage

| Command                                 | Permission        | Description                                                        |
|-----------------------------------------|-------------------|--------------------------------------------------------------------|
| `/me <action>`                          | `rpplugin.use`    | Describes your character's action in the third person.             |
| `/do <action>`                          | `rpplugin.use`    | Describes an event or environmental action nearby.                 |
| `/roll <number>`                        | `rpplugin.use`    | Rolls a random number from 1 to the given value.                   |
| `/roll <min>-<max>`                     | `rpplugin.use`    | Rolls a random number in the given range.                          |
| `/roll <amount>d<sides>[+/-<modifier>]` | `rpplugin.use`    | Rolls dice with optional modifier. Examples: `2d6+3`, `1d20`.      |
| `/try <action>`                         | `rpplugin.use`    | Attempts an action with a configurable chance of success.          |
| `/whisper <message>`                    | `rpplugin.use`    | Sends a quiet message to players within half the default distance. |
| `/yell <message>`                       | `rpplugin.use`    | Sends a loud message to players within twice the default distance. |
| `/emote <emote> [target]`               | `rpplugin.use`    | Performs a predefined emote, optionally targeting a player.        |
| `/rp help`                              | None              | Shows command help and available emotes.                           |
| `/rp reload`                            | `rpplugin.reload` | Reloads `config.yml` without restarting the server.                |

Permissions are defined in `plugin.yml`: `rpplugin.use` defaults to `true` (all players) and `rpplugin.reload` defaults to `op`. You can override them in your server's permission plugin (such as LuckPerms).

## Configuration

The plugin generates `plugins/RPPlugin/config.yml`. The complete default configuration is:

```yaml
language: "en"

settings:
  message_distance: 100.0
  use_distance: true
  try_success_chance: 0.5

formats:
  me: "&d* %player% %action% *"
  do: "&e* %action% (%player%) *"
  roll_simple: "&a%player% rolls %roll% (1-%max%)"
  roll_range: "&a%player% rolls %roll% (%min%-%max%)"
  roll_dice: "&a%player% rolls %roll% (%expression%)"
  try_success: "&9%player% tries to %action% and succeeds!"
  try_fail: "&9%player% tries to %action% and fails."
  whisper: "&7[Whisper] %player%: %message%"
  yell: "&c[Yell] %player%: %message%"
  emote: "&6* %player% %emote% %target% *"

emotes:
  wave: "waves"
  cry: "cries"
  dance: "dances"
  laugh: "laughs"
  bow: "bows"
  nod: "nods"
  shake: "shakes head"
  shrug: "shrugs"
  smile: "smiles"
  wink: "winks"

messages:
  en:
    player_only: "&cThis command can only be used by players."
    no_permission: "&cYou do not have permission to use this command."
    reloaded: "&aRPPlugin configuration reloaded."
    me_usage: "&cUsage: /me <action>"
    do_usage: "&cUsage: /do <action>"
    roll_usage: "&cUsage: /roll <number> or /roll <min>-<max> or /roll <amount>d<sides>[+/-<modifier>]"
    try_usage: "&cUsage: /try <action>"
    whisper_usage: "&cUsage: /whisper <message>"
    yell_usage: "&cUsage: /yell <message>"
    emote_usage: "&cUsage: /emote <emote> [target]"
    positive_number: "&cPlease provide a valid positive number within allowed limits."
    help_header: "&6=== Roleplay Plugin Commands ==="
    me_description: "&b/me <action> &7- Express an action in the third person."
    do_description: "&b/do <action> &7- Describe an action or event happening nearby."
    roll_description: "&b/roll <expr> &7- Roll a number, range, or dice."
    try_description: "&b/try <action> &7- Attempt an action with configurable success chance."
    whisper_description: "&b/whisper <message> &7- Send a quiet message nearby."
    yell_description: "&b/yell <message> &7- Send a loud message farther away."
    emote_description: "&b/emote <emote> [target] &7- Perform a predefined emote."
    emotes_list: "&eAvailable emotes: &f%emotes%"
    help_description: "&b/rp help &7- Show this help message."
    reload_description: "&b/rp reload &7- Reload plugin configuration."
    rp_help_usage: "&cUsage: /rp help"
    emote_not_found: "&cEmote not found. Use /rp help to see available emotes."

  ru:
    player_only: "&cТолько игроки могут использовать эти команды."
    no_permission: "&cУ вас недостаточно прав для выполнения этой команды."
    reloaded: "&aКонфигурация RPPlugin перезагружена."
    me_usage: "&cИспользование: /me <действие>"
    do_usage: "&cИспользование: /do <действие>"
    roll_usage: "&cИспользование: /roll <число> или /roll <мин>-<макс> или /roll <кол-во>d<грани>[+/-<модификатор>]"
    try_usage: "&cИспользование: /try <действие>"
    whisper_usage: "&cИспользование: /whisper <сообщение>"
    yell_usage: "&cИспользование: /yell <сообщение>"
    emote_usage: "&cИспользование: /emote <эмоция> [цель]"
    positive_number: "&cУкажите корректное положительное число в допустимых пределах."
    help_header: "&6=== Справка по RP командам ==="
    me_description: "&b/me <действие> &7- Описывает действие персонажа от третьего лица."
    do_description: "&b/do <действие> &7- Описывает происходящее действие или событие."
    roll_description: "&b/roll <выражение> &7- Бросает число, диапазон или кости."
    try_description: "&b/try <действие> &7- Пытается выполнить действие с настраиваемым шансом."
    whisper_description: "&b/whisper <сообщение> &7- Отправляет тихое сообщение поблизости."
    yell_description: "&b/yell <сообщение> &7- Отправляет громкое сообщение на большую дистанцию."
    emote_description: "&b/emote <эмоция> [цель] &7- Выполняет выбранную эмоцию."
    emotes_list: "&eДоступные эмоции: &f%emotes%"
    help_description: "&b/rp help &7- Показывает это сообщение."
    reload_description: "&b/rp reload &7- Перезагружает конфигурацию плагина."
    rp_help_usage: "&cИспользование: /rp help"
    emote_not_found: "&cЭмоция не найдена. Используйте /rp help для списка эмоций."

```

`language` selects the message set. Built-in values are `en` and `ru`. `message_distance` controls the default range for `/me`, `/do`, `/try`, and `/emote`. `/whisper` uses half of this value (`0.5x`), while `/yell` uses twice this value (`2.0x`). `use_distance` disables distance checks when set to `false`, making messages global. `try_success_chance` sets the success probability for `/try` and accepts values from `0.0` to `1.0`. `formats` defines output for each command and supports `&` color codes and placeholders (`%player%`, `%action%`, `%message%`, `%target%`, `%emote%`, `%roll%`, `%min%`, `%max%`, `%expression%`). `emotes` maps emote keys to action text. Add new emotes by adding keys under `emotes`.

Messages are under `messages`. To add a language, copy the `en` or `ru` block, translate the values, and set `language` to the new key.

## Compatibility

* Minecraft: 1.16 - 26.3
* Platform: Paper, Spigot, Bukkit
* Java: Java 17 or newer recommended (supported by modern Paper/Spigot builds)

No known incompatibilities with other plugins or libraries.

## Technologies

* Language: Java
* Platform API: Bukkit, Spigot, Paper
* Build: standard plugin JAR
* Key dependencies: none

## License

This project is distributed under the [GNU General Public License v3.0](LICENSE).