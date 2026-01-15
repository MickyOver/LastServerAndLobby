# LastServerAndLobby

A lightweight **Velocity proxy** plugin that provides:

- **/lobby** → sends the player to your configured lobby server
- **/last** → sends the player back to the last backend server they visited
- Optional **persistent storage** (`data.yml`)
- Optional **movement logs** written per proxy startup session

---

## ✅ Features

### Player commands
- `/lobby` (and configurable aliases like `/hub`, `/exit`, etc.)
- `/last` (and configurable aliases like `/return`, `/volver`, etc.)

### Admin command
- `/lastserver reload` → reloads the config.yml
- `/lastserver dump` → prints internal plugin memory stats (diagnostic)

### Storage system
- Saves player last server into memory, and optionally into disk (`data.yml`)
- Supports save modes:
  - `TIME` (every X seconds)
  - `MOVES` (after X backend changes)
  - `BOTH`

### Movement logging
Creates a new log file **on every proxy startup**, stored in:

plugins/lastserverandlobby/logs/

Example output:

[2026-01-15 23:15:05] JOIN | name=Test2 | uuid=49361b7c-755d-3014-9a74-cab917bf8d52
[2026-01-15 23:15:06] SWITCH | name=Test2 | uuid=49361b7c-755d-3014-9a74-cab917bf8d52 | from=JOIN | to=auth
[2026-01-15 23:15:11] SWITCH | name=Test2 | uuid=49361b7c-755d-3014-9a74-cab917bf8d52 | from=auth | to=lobby
[2026-01-15 23:16:53] QUIT | name=Test2 | uuid=49361b7c-755d-3014-9a74-cab917bf8d52 | from=lobby | to=DISCONNECT


Logging output can be configured independently for:
- writing to disk
- writing to console

---

## ⚙️ Installation

1. Download the `.jar`
2. Put it into your Velocity plugins folder:

Velocity/plugins/

3. Restart Velocity

---

## 🧾 Configuration

The plugin creates:

plugins/lastserverandlobby/config.yml
plugins/lastserverandlobby/data.yml
plugins/lastserverandlobby/logs/

---

## 🔐 Permissions

| Permission | Description |
|----------|-------------|
| `lastserverandlobby.lobby` | Allows `/lobby` |
| `lastserverandlobby.last` | Allows `/last` |
| `lastserverandlobby.admin` | Allows `/lastserver reload` and `/lastserver dump` |

---

## ✅ Compatibility
- Velocity 3.x (tested on 3.4.0 snapshot builds)
- Works with LuckPerms Velocity

---

## 📌 Support
If you find a bug or want a feature request, open an Issue on GitHub.

---

## 📜 License
MIT License (see `LICENSE` file).