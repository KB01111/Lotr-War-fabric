# Recruits Fabric

A Fabric Minecraft mod for **Minecraft 26.1.2** that adds commandable villager recruits with combat AI, formations, and group management. Inspired by the [Recruits Forge mod](https://github.com/talhanation/recruits) by talhanation, rebuilt from scratch as an efficient Fabric implementation.

---

## Features (Planned)

### Recruit Types
| Entity | Role |
|---|---|
| Recruit | Basic melee combatant |
| Shieldman | Shield-bearing defensive unit |
| Bowman | Ranged archer |
| Crossbowman | Crossbow-wielding ranged unit |
| Horseman | Mounted melee cavalry |
| Nomad | Mounted archer |

### Core Systems
- **Recruitment** — Hire recruits via Noble Villagers at recruit table blocks, paid with emeralds
- **Combat AI** — Smart melee, ranged, shield blocking, eating/healing, flee from danger
- **Command System** — Per-recruit inventory screen + group command screen with keyboard shortcut
- **Aggro Modes** — Passive / Neutral / Aggressive / Raid
- **Follow Modes** — Follow / Hold Position / Wander / Move to Position
- **Mounted Combat** — Horseman and Nomad auto-mount/dismount horses
- **Group Assignment** — Assign recruits to groups and issue group-wide commands
- **Equipment** — Full armor + weapon inventory with auto-equip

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
│   │   ├── event/                 # Event handlers
│   │   └── config/                # JSON config system
│   └── resources/
│       └── assets/recruitsfabric/ # Textures, lang files, models
└── client/                        # Client-only code
    ├── kotlin/com/recruitsfabric/client/
    │   ├── RecruitsFabricClient.kt # Client entrypoint
    │   ├── gui/                    # Screen classes
    │   ├── render/                 # Entity renderers
    │   └── model/                  # Model layer registration
    └── resources/
```

---

## Implementation Plan

**Phase 1:** Project skeleton + entity/block/item registration  
**Phase 2:** Entity synched data, inventory, NBT persistence  
**Phase 3:** Core AI goals (combat, follow, hold position, eat, shield)  
**Phase 4:** Mounted units (Horseman, Nomad)  
**Phase 5:** Networking + player interaction  
**Phase 6:** GUI screens and container menus  
**Phase 7:** Recruitment system + Noble Villager  
**Phase 8:** Client rendering  
**Phase 9:** JSON configuration system  
**Phase 10:** Basic group assignment  

---

## Design Decisions

- **Flat entity hierarchy** — Two-level inheritance vs. the original's four levels
- **Consolidated networking** — 6 payload types with action enums instead of 105 individual message classes
- **Kotlin primary** — Entrypoints and game logic in Kotlin; mixins in Java
- **No external corelib dependency** — Vanilla `AbstractContainerMenu` instead of third-party inventory helpers
- **Vanilla `PathfinderMob`** — Async pathfinding deferred as a later performance optimization

---

## License

All Rights Reserved. This mod is a personal project.

---

## Credits

Inspired by the original [Recruits mod](https://github.com/talhanation/recruits) by [talhanation](https://github.com/talhanation). This is an independent reimplementation — no code from the original mod is used.
