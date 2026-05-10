# Title

A simple Paper plugin that lets players set a coloured `[Title]` prefix in front of their name in chat and the tab list.

## Usage

```
/title <color> <title>            Set your own title
/title clear                      Clear your own title
/title <player> <color> <title>   Set another player's title
/title <player> clear             Clear another player's title
```

**Example:** `/title red Redstoner` → your name appears as `[Redstoner] Happuuuu` in chat and tab.

Hex colors are supported too: `/title #FF6600 Builder`

**Available colors:** `black`, `dark_blue`, `dark_green`, `dark_aqua`, `dark_red`, `dark_purple`, `gold`, `gray`, `dark_gray`, `blue`, `green`, `aqua`, `red`, `light_purple`, `yellow`, `white`

## Permissions

| Permission | Description | Default |
|---|---|---------|
| `title.use` | Set and clear your own title | true    |
| `title.others` | Set and clear other players' titles | op      |

## Building

Requires JDK 21.

```bash
./gradlew jar
```

Drop the jar from `build/libs/` into your server's `plugins/` folder.

## Compatibility

- Paper 1.21.1+
- Java 21+
- Works with Geyser
