# ⚡ COBBELVORSE

> *A creature-battling MMO engine carved directly into the Paper API — no mod loaders, no compromise, just pure server-side Java.*

```
 ██████╗ ██████╗ ██████╗ ██████╗ ███████╗██╗    ██╗   ██╗ ██████╗ ██████╗ ███████╗███████╗
██╔════╝██╔═══██╗██╔══██╗██╔══██╗██╔════╝██║    ██║   ██║██╔═══██╗██╔══██╗██╔════╝██╔════╝
██║     ██║   ██║██████╔╝██████╔╝█████╗  ██║    ██║   ██║██║   ██║██████╔╝███████╗█████╗
██║     ██║   ██║██╔══██╗██╔══██╗██╔══╝  ██║    ╚██╗ ██╔╝██║   ██║██╔══██╗╚════██║██╔══╝
╚██████╗╚██████╔╝██████╔╝██████╔╝███████╗███████╗╚████╔╝ ╚██████╔╝██║  ██║███████║███████╗
 ╚═════╝ ╚═════╝ ╚═════╝ ╚═════╝ ╚══════╝╚══════╝ ╚═══╝   ╚═════╝ ╚═╝  ╚═╝╚══════╝╚══════╝
```

[![Paper 1.20.4](https://img.shields.io/badge/Paper-1.20.4-blue?style=flat-square)](https://papermc.io)
[![Java 17](https://img.shields.io/badge/Java-17-orange?style=flat-square)](https://adoptium.net)
[![Maven](https://img.shields.io/badge/Build-Maven-red?style=flat-square)](https://maven.apache.org)
[![License: MIT](https://img.shields.io/badge/License-MIT-green?style=flat-square)](LICENSE)
[![Status](https://img.shields.io/badge/Status-Early%20Dev-yellow?style=flat-square)]()

---

## 🧠 What Is Cobbelvorse?

Cobbelvorse is a **server-side Paper plugin** that engineers a full creature-battling MMO loop inside vanilla Minecraft — no Fabric, no Forge, no client mods required. Players connect with a completely vanilla client and get a creature-taming, gym-conquering, mega-evolving RPG on top.

The entire system runs in the Paper event pipeline: player state is tracked per-UUID in memory (with persistence planned via YAML/SQLite), commands hook into Bukkit's `CommandExecutor` interface, and progression logic lives in isolated system classes that get wired up at `onEnable()`.

This is **not a Cobblemon port**. Cobblemon is a Fabric/Forge client mod. Cobbelvorse is a **Paper plugin** — it runs purely on the server, works with any 1.20.4 Java client, and owns every mechanic from scratch.

---

## 🏗️ Architecture Deep Dive

### Plugin Lifecycle

```
JVM Classloader
      │
      ▼
JavaPlugin.onEnable()
      │
      ├── CommandExecutor registered → Bukkit CommandMap
      ├── Player state maps initialized (UUID → data)
      ├── Systems instantiated (Battle, Crafting, MegaEvo)
      └── Config loaded via ConfigManager
```

Paper calls `onEnable()` on the main server thread during plugin load. All our maps (`starterChoices`, `playerLevels`, `playerExp`, `battleCooldowns`) are `HashMap<UUID, T>` instances living on the heap for the plugin's lifetime. No static state — everything is owned by the plugin instance, so hot-reloads (`/reload confirm`) don't bleed state across instances.

### Command Dispatch

```
Player sends "/cobbelvorse battle"
      │
      ▼
Bukkit CommandMap.dispatch()
      │
      ▼
CobbelvorsPlugin.onCommand(sender, command, label, args[])
      │
      ├── instanceof check: Player? → cast via pattern matching (Java 16+)
      ├── args[0] routing → handleBattleCommand(player)
      └── Returns true → no default usage message printed
```

We use Java 16 pattern matching (`sender instanceof Player player`) to eliminate the explicit cast. The command router is a simple `if/else` chain right now — as commands grow this will graduate to a `Map<String, CommandHandler>` dispatch table or a dedicated command framework like ACF.

### Player State Model

```java
Map<UUID, String>  starterChoices   // "fire" | "water" | "grass"
Map<UUID, Integer> playerLevels     // current level, default 1
Map<UUID, Integer> playerExp        // cumulative EXP this session
Map<UUID, Integer> battleCooldowns  // presence = on cooldown
```

State is keyed by `UUID` (not player name) — this is critical. Player names are mutable in Minecraft; UUIDs are the stable identity. Using names as keys is a classic plugin bug that causes data loss on name changes.

**Current limitation:** all state is in-memory only. On server restart, everything resets. Persistence via `FileConfiguration` (YAML) or JDBC (SQLite with HikariCP connection pool) is the next infrastructure milestone.

### EXP & Leveling Formula

```
EXP threshold to level up = currentLevel × 20

Example:
  Level 1 → needs 20 EXP  (2 battles)
  Level 2 → needs 40 EXP  (4 battles)
  Level 5 → needs 100 EXP (10 battles)
  Level 10 → needs 200 EXP
```

Each battle awards a flat `+10 EXP`. This is placeholder math — the production formula will use a cubic growth curve similar to classic creature games: `floor(0.8 × n³)` or equivalent to create meaningful late-game grind without killing early progression.

---

## ✅ Current Feature State

| System | Class | Status | Notes |
|---|---|---|---|
| Starter Selection | `CobbelvorsPlugin` | ✅ Working | Persists per session, gives reward item |
| EXP Gain | `CobbelvorsPlugin` | ✅ Working | +10 EXP per battle command |
| Level Up | `CobbelvorsPlugin` | ✅ Working | Threshold = `level × 20` |
| Battle Cooldown | `CobbelvorsPlugin` | ✅ Working | Map presence check, no timer yet |
| Status Display | `CobbelvorsPlugin` | ✅ Working | Shows starter, level, EXP |
| Battle System | `BattleSystem` | 🔨 Stubbed | start/stop scaffold only |
| Crafting System | `CraftingSystem` | 🔨 Stubbed | Item list defined, no recipes yet |
| Mega Evolution | `MegaEvolutionSystem` | 🔨 Stubbed | Eligibility check only |
| Config Manager | `ConfigManager` | 🔨 Stubbed | Shell class, no I/O yet |
| Persistence | — | 📋 Planned | YAML or SQLite |
| Gym Arenas | — | 📋 Planned | Badge + unlock system |
| Wild Encounters | — | 📋 Planned | Mob-based trigger logic |
| Region System | — | 📋 Planned | Zone gating + warp logic |

---

## 🎮 Commands

```
/cobbelvorse help                  Show all commands
/cobbelvorse starter <fire|water|grass>  Pick your starter creature
/cobbelvorse status                View level, EXP, starter
/cobbelvorse battle                Simulate a battle, gain EXP
/gym <info|join|leave>             Gym arena interaction  [stub]
/battle <start|stop>               Direct battle control  [stub]
/craft <item|list>                 Custom crafting menu   [stub]
/mega <evolve|info>                Mega Evolution system  [stub]
/region <info|list>                Region explorer        [stub]
```

**Alias:** `/cv` → `/cobbelvorse`

---

## 🧪 Starter Rewards

Starter items are vanilla materials that serve as progression tokens — they'll be replaced with custom `ItemMeta`-tagged items (custom model data + NBT lore) once the item system is built out.

| Starter | Current Item | Planned Custom Item |
|---|---|---|
| 🔥 Fire | `BLAZE_POWDER` | Custom NBT fire token with lore |
| 💧 Water | `WATER_BUCKET` | Custom NBT water token with lore |
| 🌿 Grass | `OAK_SAPLING` | Custom NBT grass token with lore |

Custom items will use `ItemStack` + `ItemMeta.setCustomModelData(int)` paired with a resource pack for visual overrides — still vanilla-compatible on the network level.

---

## 🗂️ Package Structure

```
com.cobbelvorse/
├── CobbelvorsPlugin.java          ← JavaPlugin entry point + CommandExecutor
│                                     onEnable / onDisable / onCommand
│                                     Player state maps (UUID keyed)
│                                     EXP/level/battle logic
│
├── commands/
│   └── CommandRegistrar.java      ← Command name constants array
│                                     Will expand to per-command handler classes
│
├── systems/
│   ├── BattleSystem.java          ← startBattle / stopBattle scaffold
│   │                                 Future: turn-based state machine, move sets
│   ├── CraftingSystem.java        ← Craftable item registry (List<String>)
│   │                                 Future: ShapedRecipe / ShapelessRecipe wiring
│   └── MegaEvolutionSystem.java   ← canEvolve(itemName) check
│                                     Future: UUID progress tracking, animation hooks
│
└── config/
    └── ConfigManager.java         ← Settings shell
                                      Future: FileConfiguration YAML I/O
```

---

## � Planned Technical Stack

### Persistence Layer (Next Milestone)
```
Option A — YAML (simple, no deps)
  FileConfiguration → plugins/Cobbelvorse/players/<uuid>.yml
  Load on PlayerJoinEvent, save on PlayerQuitEvent + periodic autosave

Option B — SQLite + HikariCP (scalable)
  Single file DB: plugins/Cobbelvorse/data.db
  HikariCP connection pool (bundled in JAR via maven-shade-plugin)
  Schema:
    CREATE TABLE players (
      uuid TEXT PRIMARY KEY,
      starter TEXT,
      level INTEGER DEFAULT 1,
      exp INTEGER DEFAULT 0
    );
```

### Battle Engine (Upcoming)
```
Turn-based state machine per active fight:
  IDLE → CHALLENGE_SENT → ACCEPTED → TURN_PLAYER → TURN_OPPONENT → RESULT → IDLE

BukkitScheduler.runTaskLater() for move timeouts
PacketEvents / ProtocolLib for custom UI overlays (optional)
BossBar API (Paper native) for HP display
```

### Gym System (Upcoming)
```
GymArena {
  UUID leaderUUID
  Location[] boundingBox
  int requiredLevel
  List<Badge> rewards
}

Badge stored as custom ItemStack with PersistentDataContainer tag:
  NamespacedKey key = new NamespacedKey(plugin, "badge_id");
  meta.getPersistentDataContainer().set(key, PersistentDataType.STRING, "gym1");
```

### Region Gating (Upcoming)
```
PlayerMoveEvent listener → check if player crossed region boundary
  └── if locked: teleport back + send deny message
  └── if unlocked (has badge): allow + play sound/particle effect

Regions defined in config.yml as WorldGuard regions or custom AABB checks
```

---

## 🗺️ World: Cobbelvale Region 1

```
[ Stonefall Village ]──────►[ Meadowgrove Route ]──────►[ Reedwatch Hub ]
  Starter selection            Low-level encounters         Advanced routes
  Tutorial NPCs                First crafting mats          Quest board
  Healing post                 Route grinding               Trainer fights
        │                                                         │
        │                                              ┌──────────┘
        │                                              ▼
        │                                    [ Marrowfen Swamp ]
        │                                      Swamp biome zone
        │                                      Mid-level fights
        │                                      Gym #2 arena
        │                                      Fishing + potions
        │                                              │
        │                                              ▼
        │                                    [ Ironspire Peaks ]
        │                                      Mountain/cave biome
        │                                      High-level encounters
        │                                      Gym #3 arena
        │                                      Rare ore drops
        │                                              │
        └──────────────────────────────────────────────►
                                                        ▼
                                             [ Skyspire Ridge ] ⚡
                                               ENDGAME ZONE
                                               Legendary encounters
                                               Elite trainer gauntlet
                                               Mega Evolution unlock
```

---

## 🧬 Custom Items (Planned)

All custom items will be `ItemStack` objects tagged with `PersistentDataContainer` entries so they survive serialization and can be identified plugin-side without fragile name matching.

| Item | PDC Key | Purpose |
|---|---|---|
| 🗺️ Mega Map | `cobbelvorse:mega_map` | Tracks mega progression milestones |
| 💎 Mega Stone | `cobbelvorse:mega_stone` | Required for Mega Evolution trigger |
| 🪙 Starter Token | `cobbelvorse:starter_token` | Proof of starter bond, quest item |
| 🏅 Battle Badge | `cobbelvorse:badge_<gym_id>` | Gym completion proof, region key |

---

## 🛠️ Tech Stack

| Layer | Tech | Version |
|---|---|---|
| Server API | Paper | 1.20.4-R0.1-SNAPSHOT |
| Language | Java | 17 (LTS) |
| Build | Maven | 3.x |
| Compiler target | `javac --release` | 17 |
| Pattern matching | Java 16 feature | `instanceof Player p` |
| Records / Sealed | Java 17 features | Planned for data models |

---

## 🔧 Build & Deploy

```bash
# Build
mvn clean package

# Output
target/cobbelvorse-1.0-SNAPSHOT.jar

# Deploy to local test server
copy target\cobbelvorse-1.0-SNAPSHOT.jar C:\path\to\server\plugins\

# Reload without restart (careful with state)
/reload confirm

# Or full restart for clean state
stop  →  start server
```

**Maven shade plugin** will be added when we bundle HikariCP or other compile-scoped deps — right now the only dependency is `paper-api` which is `provided` scope (already on the server classpath).

---

## 📋 Phase 1 Checklist

### Infrastructure
- [x] Maven project scaffold with Paper API dependency
- [x] `JavaPlugin` entry point with `onEnable` / `onDisable`
- [x] `CommandExecutor` wired to `/cobbelvorse`
- [x] UUID-keyed player state maps
- [x] System class stubs (Battle, Crafting, MegaEvo, Config)
- [ ] `PlayerJoinEvent` / `PlayerQuitEvent` listeners
- [ ] YAML persistence for player state
- [ ] `maven-shade-plugin` config for fat JAR when needed

### Gameplay
- [x] Starter selection (fire / water / grass)
- [x] Starter reward items
- [x] EXP gain on battle command
- [x] Level-up logic with threshold formula
- [x] Battle cooldown (presence-based)
- [x] Status display command
- [ ] Battle cooldown timer (BukkitScheduler)
- [ ] Wild encounter trigger (EntityDeathEvent or custom mob tags)
- [ ] Gym arena with battle flow + badge reward
- [ ] Region lock / unlock system
- [ ] Full crafting recipes (ShapedRecipe API)
- [ ] Mega Evolution activation with animation

---

## ⚠️ IP Notice

Cobbelvorse is an entirely original project. It does not use, bundle, or derive from the assets or code of Cobblemon, Nintendo, Game Freak, Creatures Inc., or any other rights holder. Creature-battling and gym progression are genre conventions, not protected IP. All system designs, region names, item names, and mechanics are original work created for this project.

---

## 📄 License

MIT — fork it, build on it, ship it. Just don't blame us when your players refuse to log off.

---

*Paper 1.20.4 · Java 17 · Maven · Built from scratch · No client mods required*
