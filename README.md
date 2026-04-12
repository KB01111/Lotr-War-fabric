# Recruits Fabric

A Fabric Minecraft mod for **Minecraft 26.1.2** that adds commandable villager recruits with combat AI, recruit-table hiring, and squad controls. Inspired by the [Recruits Forge mod](https://github.com/talhanation/recruits) by talhanation, rebuilt from scratch as a focused Fabric implementation.

---

## Playable Core

### Recruit Types
| Entity | Role |
|---|---|
| Recruit | Basic melee combatant |
| Shieldman | Shield-bearing defensive unit |
| Bowman | Ranged archer |
| Crossbowman | Crossbow-wielding ranged unit |
| Horseman | Mounted melee cavalry |
| Nomad | Mounted archer |

### Current Systems
- **Recruitment Loop** — Hire recruits from Noble Villagers when they stand near the matching recruit table and the player pays emeralds
- **Command System** — Shift-right-click a recruit for unit commands, or press `R` to command nearby owned recruits as a squad
- **Aggro Modes** — Passive / Neutral / Aggressive / Raid
- **Follow Modes** — Follow / Hold Position / Wander / Move to Position
- **Combat Roles** — Melee, shield, bow, crossbow, and mounted recruits with default loadouts
- **Equipment & Persistence** — Per-recruit inventory, synced combat state, and save/load support

### Future Phases
- Formations (Line, Square, Circle, Wedge)
- Faction system with diplomacy (Ally / Neutral / Enemy)
- Territory claiming and siege mechanics
- Patrol routes and waypoints
- World map with territory visualization
- Messenger NPCs for diplomacy

---

## Requirements

| Dependency | Version |
|---|---|
| Minecraft | 26.1.2 |
| Fabric Loader | >= 0.18.6 |
| Fabric API | 0.145.4+26.1.2 |
| Fabric Language Kotlin | 1.13.10+kotlin.2.3.20 |
| Java | >= 25 |

---

## Development Setup

### Prerequisites
- JDK 25+
- IntelliJ IDEA (recommended) or Eclipse

### Clone and Build
```bash
git clone https://github.com/KB01111/Lotr-War-fabric.git
cd Lotr-War-fabric
./gradlew build
```

The wrapper and Gradle toolchain are pinned for **Java 25**. If you have multiple JDKs installed, make sure a JDK 25 install is available.

### Run in Development
```bash
# Launch Minecraft client with the mod
./gradlew runClient

# Launch a dedicated server
./gradlew runServer
```

### Generate Sources (for IDE navigation into Minecraft internals)
```bash
./gradlew genSources
```

---

## Project Structure

```
src/
├── main/                          # Server-side + common code
│   ├── kotlin/com/recruitsfabric/
│   │   ├── RecruitsFabric.kt      # Mod entrypoint
│   │   ├── init/                  # Registration (entities, blocks, items, menus)
│   │   ├── entity/                # Entity classes + AI goals
│   │   ├── network/               # Network payloads
│   │   ├── inventory/             # Container menus
│   │   ├── block/                 # Block classes
│   │   └── command/               # Player command registration
│   └── resources/
│       └── assets/recruitsfabric/ # Textures, lang files, models
└── client/                        # Client-only code
    ├── kotlin/com/recruitsfabric/client/
    │   ├── RecruitsFabricClient.kt # Client entrypoint
    │   ├── screen/                 # Screen classes
    │   ├── render/                 # Entity renderers
    │   └── model/                  # Model layer registration
    └── resources/
```

---

## Current Priorities

- Stabilize the playable recruitment, command, and combat loop
- Broaden game tests around noble hiring, movement commands, and mounted behavior
- Polish assets and balance before tackling formations and diplomacy systems

---

## Design Decisions

- **Flat entity hierarchy** — Two-level inheritance vs. the original's four levels
- **Consolidated networking** — one client-to-server command payload plus one server-to-client screen payload instead of per-action packet sprawl
- **Kotlin primary** — Entrypoints and game logic in Kotlin; mixins in Java
- **No external corelib dependency** — Vanilla `AbstractContainerMenu` instead of third-party inventory helpers
- **Vanilla `PathfinderMob`** — Async pathfinding deferred as a later performance optimization

---

## License

All Rights Reserved. This mod is a personal project.

---

## Credits

Inspired by the original [Recruits mod](https://github.com/talhanation/recruits) by [talhanation](https://github.com/talhanation). This is an independent reimplementation — no code from the original mod is used.
