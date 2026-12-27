# Map Hold

Client-side NeoForge 1.21.1 mod. Keeps Create Linked Controller / Lectern Controller and Create Aeronautics
Linked Typewriter inputs held while Xaero's World Map or Diorama is open, so your aircraft doesn't drop when you check the map.

## Behavior

- Map open: held keys stay held; keys typed on the map are not sent to the controller/typewriter.
- Map closed (M or Esc): live keyboard takes over again; keys released while on the map are released.
- The Esc that closes the map does not exit controller/typewriter mode.

## Requirements

- Minecraft 1.21.1, NeoForge 21.1+
- [Xaero's World Map](https://modrinth.com/mod/xaeros-world-map) or [Diorama](https://modrinth.com/mod/diorama-map)
- Create 6.x and Create Aeronautics 1.3.x

Client only. Not needed on the server.

## Config

`config/maphold-client.toml`

| Key | Default | |
|---|---|---|
| `holdLinkedController` | `true` | Linked Controller + Lectern Controller |
| `holdLinkedTypewriter` | `true` | Linked Typewriter |
| `freezeDiorama` | `true` | Hold inputs on Diorama's screens (map, waypoints, settings) |
| `freezeScreens` | `["xaero.map.gui.*"]` | Screen class names, or package prefix ending in `*` |
