# exStats

Tracks kills, deaths, K/D and killstreaks per player, with PlaceholderAPI placeholders and Discord webhook milestones.

## Requirements

- Paper 1.21.4+
- Java 21
- PlaceholderAPI (optional)
- Floodgate (optional, native forms for Bedrock players)

## Commands

| Command | Description | Permission |
| --- | --- | --- |
| `/stats [player]` | Show statistics | `exstats.use` |
| `/statstop [kills\|deaths\|killstreak\|kd]` | Show the top list | `exstats.use` |
| `/statsreload` | Reload config and language | `exstats.reload` |

## Placeholders

| Placeholder | Description |
| --- | --- |
| `%exstats_kills%` | Kills |
| `%exstats_deaths%` | Deaths |
| `%exstats_kd%` | K/D ratio |
| `%exstats_killstreak%` | Current killstreak |
