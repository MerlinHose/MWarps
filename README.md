# MWarps

[![MWarps](https://api.mcbanners.com/banner/resource/hangar/MWarps/banner.png?background__template=DARK_GUNMETAL)](https://hangar.papermc.io/MerlinHose/MWarps)
[![MWarps](https://img.shields.io/hangar/dt/MWarps?link=https%3A%2F%2Fhangar.papermc.io%2FMerlinHose%2FMWarps&style=flat)](https://hangar.papermc.io/MerlinHose/MWarps)
[![MWarps](https://img.shields.io/hangar/stars/MWarps?link=https%3A%2F%2Fhangar.papermc.io%2FMerlinHose%2FMWarps&style=flat)](https://hangar.papermc.io/MerlinHose/MWarps)
[![MWarps](https://img.shields.io/hangar/views/MWarps?link=https%3A%2F%2Fhangar.papermc.io%2FMerlinHose%2FMWarps&style=flat)](https://hangar.papermc.io/MerlinHose/MWarps)

A lightweight and configurable warp system for Paper servers.

Ein leichtgewichtiges und konfigurierbares Warp-System fuer Paper-Server.

---

## English

### Features

- Create, update, move, rename and delete warps
- Teleport yourself or other players to warps
- Configurable teleport delay and cooldown
- Cancel teleportation when moving, taking damage or dying
- Per-warp permissions
- Hidden warps
- Per-warp display name, description and icon
- Per-warp teleport delay and cooldown overrides
- Sort order for warp menus
- Warp GUI with pagination
- Configurable GUI layout, buttons and filler items
- MiniMessage support
- Configurable sounds and particles
- Delay and cooldown bypass permissions
- Tab completion for commands, warps, players and settings
- Persistent YAML storage
- Safe reload handling
- Warp and configuration validation

### Commands

```text
/warp <name>
/warp <name> <player>
/warp info <name>
/warp edit <name> <setting> <value>
/warp rename <old> <new>
/warp move <name>
/warp reload

/setwarp <name>
/delwarp <name>
/warps
```

### Warp Settings

Available settings for:

```text
/warp edit <name> <setting> <value>
```

```text
permission
delay
cooldown
hidden
icon
displayname
description
sort
```

### Permissions

```text
mwarps.warp
mwarps.list
mwarps.warp.others

mwarps.bypass.delay
mwarps.bypass.cooldown
mwarps.bypass

mwarps.admin.setwarp
mwarps.admin.delwarp
mwarps.admin.reload
mwarps.admin.info
mwarps.admin.edit
mwarps.admin.rename
mwarps.admin.move
mwarps.admin.viewhidden
mwarps.admin
```

### Requirements

- Paper
- Java version supported by your Paper server version

### Storage

Warps are stored in:

```text
plugins/MWarps/warps.yml
```

General settings are stored in:

```text
plugins/MWarps/config.yml
```

---

## Deutsch

### Funktionen

- Warps erstellen, aktualisieren, verschieben, umbenennen und loeschen
- Sich selbst oder andere Spieler zu Warps teleportieren
- Konfigurierbarer Teleport-Delay und Cooldown
- Teleport bei Bewegung, Schaden oder Tod abbrechen
- Eigene Berechtigungen pro Warp
- Versteckte Warps
- Eigener Anzeigename, Beschreibung und Icon pro Warp
- Eigene Delay- und Cooldown-Werte pro Warp
- Sortierreihenfolge fuer das Warp-Menue
- Warp-GUI mit mehreren Seiten
- Konfigurierbares GUI-Layout, Buttons und Fuell-Items
- MiniMessage-Unterstuetzung
- Konfigurierbare Sounds und Partikel
- Bypass-Berechtigungen fuer Delay und Cooldown
- Tab-Vervollstaendigung fuer Commands, Warps, Spieler und Einstellungen
- Persistente YAML-Speicherung
- Sicheres Reload-System
- Validierung von Warps und Konfigurationen

### Befehle

```text
/warp <name>
/warp <name> <spieler>
/warp info <name>
/warp edit <name> <einstellung> <wert>
/warp rename <alt> <neu>
/warp move <name>
/warp reload

/setwarp <name>
/delwarp <name>
/warps
```

### Warp-Einstellungen

Verfuegbare Einstellungen fuer:

```text
/warp edit <name> <einstellung> <wert>
```

```text
permission
delay
cooldown
hidden
icon
displayname
description
sort
```

### Berechtigungen

```text
mwarps.warp
mwarps.list
mwarps.warp.others

mwarps.bypass.delay
mwarps.bypass.cooldown
mwarps.bypass

mwarps.admin.setwarp
mwarps.admin.delwarp
mwarps.admin.reload
mwarps.admin.info
mwarps.admin.edit
mwarps.admin.rename
mwarps.admin.move
mwarps.admin.viewhidden
mwarps.admin
```

### Voraussetzungen

- Paper
- Eine von der verwendeten Paper-Version unterstuetzte Java-Version

### Speicherung

Warps werden gespeichert unter:

```text
plugins/MWarps/warps.yml
```

Allgemeine Einstellungen werden gespeichert unter:

```text
plugins/MWarps/config.yml
```
