# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Build & Run Commands

```bash
# Build the mod JAR
./gradlew build

# Launch Minecraft client with the mod loaded
./gradlew runClient

# Launch a dedicated server
./gradlew runServer

# Generate Minecraft sources for IDE navigation into vanilla internals
./gradlew genSources

# Run unit tests (JUnit 5, no Minecraft instance needed)
./gradlew test

# Run in-world game tests (spins up a real server tick)
./gradlew runGameTest

# Run data generation (produces blockstate/model JSON files)
./gradlew runDatagen
```

Run a single test class:

```bash
./gradlew test --tests "com.recruitsfabric.AggroStateTest"
```

## Key Versions

| Dependency | Version |
|---|---|
| Minecraft | 26.1.2 |
| Fabric Loader | 0.18.6 |
| Fabric API | 0.145.4+26.1.2 |
| Fabric Language Kotlin | 1.13.10+kotlin.2.3.20 |
| Java / JVM target | 25 |

## Architecture

### Source Sets

Loom's `splitEnvironmentSourceSets()` creates three source sets:

| Source set | Path | Purpose |
|---|---|---|
| `main` | `src/main/kotlin` | Server-side + common logic |
| `client` | `src/client/kotlin` | Client-only rendering, screens, keybindings |
| `gametest` | `src/gametest/java` | In-world game tests (Java) |
| `test` | `src/test/kotlin` | Pure unit tests (no Minecraft instance) |

### Entrypoints

- **`RecruitsFabric`** (`main`) — registers entities, blocks, items, menu types, sounds, network payloads, and the `/recruits` command.
- **`RecruitsFabricClient`** (`client`) — registers model layers, entity renderers, the inventory screen, the `R` keybinding, and the `OpenCommandScreenPayload` receiver.

### Entity Hierarchy (intentionally flat)

```text
PathfinderMob
  └─ AbstractRecruitEntity          # synched data, inventory, NBT, ownership, AI goals
       ├─ RecruitEntity             # basic melee
       ├─ RecruitShieldmanEntity    # shield variant
       ├─ BowmanEntity              # ranged bow
       ├─ CrossBowmanEntity         # ranged crossbow
       ├─ HorsemanEntity            # mounted melee
       └─ NomadEntity               # mounted ranged
VillagerNobleEntity                 # sells recruits at the recruit table (separate hierarchy)
```

All recruit types share synched data defined in `AbstractRecruitEntity`: `aggroState`, `followState`, `ownerUUID` (stored as a String; empty = unowned), `variant`, `hunger`, and `holdPos{X,Y,Z}` (Y = `Int.MIN_VALUE` sentinel means unset).

### Networking (Consolidated)

Two payload types carry all client↔server communication:

- **`RecruitCommandPayload`** (C→S) — one payload with a `CommandAction` enum + optional `value`/`posX`/`posY`/`posZ`. `entityId = -1` means "apply to all owned recruits in range".
- **`OpenCommandScreenPayload`** (S→C) — server tells client to open the command screen for a specific entity.

`CommandAction` enum values: `SET_AGGRO`, `SET_FOLLOW`, `SET_SHIELD`, `SET_HOLD_POS`, `SET_MOVE_POS`, `MOUNT`, `DISMOUNT`, `DISBAND`, `LISTEN`, `SET_GROUP`, `CLEAR_TARGET`, `SET_RANGED`.

All server-side payload handling lives in `ModPayloads.handleCommand`.

### State Enums

- **`AggroState`** — `PASSIVE(0)`, `NEUTRAL(1)`, `AGGRESSIVE(2)`, `RAID(3)`. `fromId()` clamps out-of-range to `NEUTRAL`.
- **`FollowState`** — `FOLLOW`, `HOLD_POSITION`, `WANDER`, `BACK_TO_POS`. `fromId()` clamps to `FOLLOW`.

### Save/Load (MC 26.x API)

MC 26.x replaces NBT `CompoundTag` read/write with `ValueOutput`/`ValueInput`. Use `output.putInt`, `output.store(key, CODEC, value)`, `input.getIntOr`, and `input.read(key, CODEC)`. Inventory is serialised via `output.list("Inventory", ItemStack.CODEC)` / `input.listOrEmpty(...)`.

### Registration Pattern

All `init/Mod*.kt` singletons (`ModEntityTypes`, `ModBlocks`, `ModItems`, `ModMenuTypes`, `ModSounds`) declare their registry objects as `@JvmField` properties and expose a `register()` function called from `RecruitsFabric.onInitialize()`. Entity attribute registration happens inside `ModEntityTypes.register()` via `FabricDefaultAttributeRegistry`.

### Testing Strategy

- **Unit tests** (`src/test/kotlin`) — use `fabric-loader-junit` with `SharedConstants.tryDetectVersion()` + `Bootstrap.bootStrap()` in `@BeforeAll`. Use JUnit 5 assertions directly (not `kotlin.test`, which conflicts with Knot classloader).
- **Game tests** (`src/gametest/java`) — written in Java, annotated with `@GameTest`, run via `./gradlew runGameTest`. They spawn entities in a real server tick via `GameTestHelper`.

### Mixins

Mixins are in Java (not Kotlin). Server mixins go in `src/main/java/.../mixin/` and are listed in `recruits-fabric.mixins.json`. Client mixins go in `src/client/java/.../client/mixin/` and are listed in `recruits-fabric.client.mixins.json`.
