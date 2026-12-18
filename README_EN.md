# 🎲 Random Meme Stacks

> 🌐 **Language**: [中文 (Chinese)](README.md) | **English**
>
> 📦 **Pure Vanilla Datapack Edition**: Prefer playing without Fabric / Forge / NeoForge? Visit the dedicated Datapack companion repository 👉 **[Quiettt/RandomMemeStacks-Datapack](https://github.com/Quiettt/RandomMemeStacks-Datapack)** (Minecraft `1.21` – `26.4.1`, zero mod loader needed!)

A **fun, delightfully absurd** multi-version × multi-loader Minecraft mod!  
Break free from the boring `64` stack limit and randomize each item type's max stack size into **`114514`, `67`, `325`, `1919810`, `404`, `996`, `2077`, `65535`**, 35+ curated meme numbers, and pure wild-random chaos integers — with **timed per-item cap locking** so each item keeps one consistent random cap for a configurable period (no inventory clutter from duplicate caps of the same item!) while different items each roll their own caps and rotate automatically on expiry!

---

## ✨ Key Features

### 1. Timed Per-Item Unified Random Max Stack Sizes (Core Mechanic)
- **Consistent Cap Per Item Type, Diverse Caps Across Items**: During its lock window (default `600s` / 10 minutes, configurable or `0` for session-fixed), every stack of the same item shares one unified random cap so it stacks cleanly without splitting into many conflicting caps, while different items each roll their own caps:
  - `Cobblestone` → unified max `114,514` (`[The Stinky Number]`)
  - `Dirt` → unified max `67` (`[Six Seven]`)
  - `Oak Planks` → unified max `325` (`[325 Lucky Constant]`)
  - `Diamond` → unified max `404` (`[404 Not Found]`)
- **Automatic Timed Rotation & Lossless Inventory Sync**:
  - When an item's lock timer expires, it automatically rolls a fresh random cap and syncs existing stacks of that item in your inventory so they continue stacking together cleanly. If an existing stack already holds more items than the new cap (e.g., `1000` items when the new cap rolls `67`), the stack safely keeps its count without ever deleting items.
  - Hover tooltips show the live remaining lock countdown (`⏳ Item cap locked: 08:42 left`).
  - Want the optional legacy chaos mode where one item can split into multiple different caps? Set `lockCapPerItemForDuration` to `false` (or run `/rms toggle lock`).
- **True Bypass Beyond 64 / 99 / 127 (Save & Multiplayer Safe)**:
  - **MC 1.20.1**: Bypasses vanilla NBT signed `byte` (`127`) count cap and adds `VarInt` network synchronization in `FriendlyByteBuf`.
  - **MC 1.21.1 – 26.4.1**: Widens `DataComponents.MAX_STACK_SIZE` (99), `ItemStack.CODEC` / `ItemStackTemplate` (99), and container limits while preserving vanilla single-item slots (armor, brewing stands, jukeboxes, etc.).
  - **Zero custom registry entries**: Safe to add to or remove from existing worlds without missing-registry warnings.
- **Crisp Auto-Scaled HUD Counts & Rich Colored Tooltips**:
  - Large numbers like `114514`, `325`, and `67` auto-scale cleanly inside the 16×16 slot (also supports `ABBREVIATE` mode like `114.5k` / `1.9M`).
  - Hover tooltips display rarity tier badges (`N / R / SR / SSR / UR / WILD`), meme titles, fill progress bars (`[███░░░░░░░]`), and absurd flavor quotes.

### 2. Absurd Meme-Number Easter Eggs (All Independently Toggleable & Tunable)
- 🎉 **Exact Stack Count Milestones**: Hitting any enabled meme number as an item stack's actual count (`67`, `325`, `404`, `996`, `114514`, `1919810`, etc.) triggers a colorful overlay banner, chime, and optional harmless mini-buff:
  - `114514` / `1919810` → Speed II + Glowing
  - `67` → Jump Boost II
  - `325` → Luck II
  - `404` → Brief 3s Invisibility (*Error 404: Stack Not Found*)
  - `996` → Haste II (*996 mining grind boost*)
- 🎰 **Zero-Lag Jackpot Block Drops**: Mining stackable blocks has a small configurable chance (default `3%`) to drop a **single stacked item entity** containing a meme quantity (e.g., `67` or `325` blocks) with zero entity lag!
- 💥 **Absurd Meme Combat Crits**: Attacking non-boss mobs has a configurable chance (default `8%`) to deal funny meme damage (`6.7`, `3.25`, `11.4514`, `23.3`, `67.0`), plus an ultra-rare `0.2%` chance for an **`114514` ULTIMATE BONK** (bosses protected by default).
- ✨ **Meme XP Bonuses**: Gaining XP has a configurable chance (default `12%`) to burst `+67`, `+114`, `+233`, `+325`, `+666`, or `+1024` bonus XP!
- 🍔 **Absurd Calorie Bursts**: Eating food has a configurable chance (default `10%`) to trigger a `67 / 325 / 114514 kcal` saturation & speed boost!
- 🎲 **Daily Lucky Meme Number & Absurd Death Score**: Displays your deterministic Daily Lucky Stack Number on join, and appends a meme survival score (e.g., `67 / 114514`) on death.

---

## 🧩 Multi-Version & Multi-Loader Compatibility Matrix

Prebuilt self-contained JARs (no extra library mods required!) are published on the [GitHub Releases](https://github.com/Quiettt/RandomMemeStacks/releases) page and generated locally into `dist/`:

| Minecraft Version Range | Build Target | Mod Loader | Java | Release JAR Filename |
|---|---|---|---|---|
| `1.20` – `1.20.4` | `1.20.1` | **Fabric** | Java 17 | `random_meme_stacks-fabric-1.20.1-1.0.0.jar` |
| `1.20` – `1.20.4` | `1.20.1` | **Forge** | Java 17 | `random_meme_stacks-forge-1.20.1-1.0.0.jar` |
| `1.21` – `1.21.1` | `1.21.1` | **Fabric** | Java 21 | `random_meme_stacks-fabric-1.21.1-1.0.0.jar` |
| `1.21` – `1.21.1` | `1.21.1` | **NeoForge** | Java 21 | `random_meme_stacks-neoforge-1.21.1-1.0.0.jar` |
| `1.21.2` – `1.21.4` | `1.21.4` | **Fabric** | Java 21 | `random_meme_stacks-fabric-1.21.4-1.0.0.jar` |
| `1.21.2` – `1.21.4` | `1.21.4` | **NeoForge** | Java 21 | `random_meme_stacks-neoforge-1.21.4-1.0.0.jar` |
| `1.21.6` – `1.21.11` | `1.21.11` | **Fabric** | Java 21 | `random_meme_stacks-fabric-1.21.11-1.0.0.jar` |
| `1.21.6` – `1.21.11` | `1.21.11` | **NeoForge** | Java 21 | `random_meme_stacks-neoforge-1.21.11-1.0.0.jar` |
| `26.1` – `26.3` | `26.3` | **Fabric** | Java 25 | `random_meme_stacks-fabric-26.3-1.0.0.jar` |
| `26.1` – `26.3` | `26.3` | **NeoForge** | Java 25 | `random_meme_stacks-neoforge-26.3-1.0.0.jar` |
| `26.4` – `26.4.1` (Latest) | `26.4.1` | **Fabric** | Java 25 | `random_meme_stacks-fabric-26.4.1-1.0.0.jar` |
| `26.4` – `26.4.1` (Latest) | `26.4.1` | **NeoForge** | Java 25 | `random_meme_stacks-neoforge-26.4.1-1.0.0.jar` |

> **Installation**: Download the single `.jar` matching your Minecraft version & loader (Fabric requires [Fabric API](https://modrinth.com/mod/fabric-api)), drop it into your `.minecraft/mods/` folder, and launch!

---

## 📦 Pure Vanilla Datapack Edition (Dedicated Companion Repository)

Want to play in **100% pure vanilla Minecraft** without installing Fabric, Forge, or NeoForge? The Datapack edition lives in its own dedicated repository:  
👉 **[https://github.com/Quiettt/RandomMemeStacks-Datapack](https://github.com/Quiettt/RandomMemeStacks-Datapack)** ([Download Datapack ZIPs](https://github.com/Quiettt/RandomMemeStacks-Datapack/releases))

- Covers Minecraft `1.21 – 1.21.4`, `1.21.5 – 1.21.11`, and `26.1 – 26.4.1` — drop into `saves/<world>/datapacks/` and run `/reload`.
- Applies real vanilla `minecraft:max_stack_size` (`1–99`), adds **Void Compression + Auto-Refill** for giant meme numbers (`325` / `114514` / `1919810`), and includes a clickable `/trigger rms_menu` chat panel.
- For **native single-slot `114514` stack rendering** without compression or **MC `1.20.1`** support, stick with the Mod JARs in this repository!

---

## ⚙️ Configuration (`config/random_meme_stacks.json`)

On first launch, the mod automatically creates `config/random_meme_stacks.json` (see [config-example/random_meme_stacks.json](config-example/random_meme_stacks.json) for a complete sample). Edit it anytime and run **`/rms reload`** in-game — no restart needed!

### Main Sections
- **`memeNumbers`**: Fully customizable list of meme numbers, weights (`weight`), Chinese & English labels, flavor quotes, rarity tiers (`N / R / SR / SSR / UR`), hex colors, and milestone effect tags. Ships with **35 curated numbers** out of the box (`114514`, `67`, `325`, `1919810`, `404`, `996`, `233`, `250`, `520`, `666`, `777`, `888`, `1024`, `1314`, `1337`, `2077`, `2333`, `4399`, `6480`, `8848`, `9001`, `10086`, `31415`, `65535`, `999999`, `42`, `69`, `420`, `64`, `99`, `100`, `128`, `256`, `512`, `999`).
- **`probabilities`**:
  - `rollChance` (`0.0–1.0`): Overall chance an eligible item gets a randomized cap.
  - `tierWeightMultipliers`: One-knob multipliers for `N`, `R`, `SR`, `SSR`, and `UR` drop rates.
  - `usePlayerLuck` & `luckInfluence`: Lets the player's Luck attribute shift weights toward rarer tiers.
  - `pityRollsForRare`: Guaranteed SR+ pity counter (set `0` to disable).
  - `enableWildRandom` / `wildRandomChance` / `wildRandomMin` / `wildRandomMax` / `wildDistribution` (`LOG_UNIFORM` or `UNIFORM`): Rolls completely arbitrary random integers in your chosen range.
  - `globalCapMultiplier`: Scales every rolled cap globally.
- **`inventory`**:
  - `lockCapPerItemForDuration` (default `true`): Keeps one unified random max stack size per item type during the lock window instead of splitting a single item into multiple caps in the inventory.
  - `capLockDurationSeconds` (default `600` = 10 min): How long an item's cap remains fixed before rotating (`0` = locked for the entire session until `/rms rotate` or `/rms reroll`).
  - `syncInventoryStacksToActiveCap` (default `true`): Syncs existing inventory stacks of an item to its active cap safely (never deleting items).
  - `allowDifferentCapsInSameInventory` / `pickupNewCapRollChance` / `rerollOnSplit` (off by default): Optional legacy chaos-mode settings when `lockCapPerItemForDuration` is `false`.
- **`itemFilter`**:
  - `affectStackable64` / `affectStackable16` / `affectUnstackable` (flip to `true` to stack `114514` diamond swords or totems!).
  - `blacklist` / `whitelist` with `*` wildcard support (shulker boxes & bundles blacklisted by default) + `perItemOverrides` for pinning fixed caps or custom pools to specific item IDs.
- **`display`**: `countDisplayMode` (`AUTO_SCALE` / `ABBREVIATE` / `VANILLA`), `abbreviateAbove`, tooltip options, and `language` (`auto` / `zh_cn` / `en_us` — set `"en_us"` for full English messages & tooltips).
- **`absurdFeatures`**: Independent toggles and probabilities for milestones, jackpot drops, meme crits, XP bonuses, calorie bursts, daily lucky numbers, and death ratings.

---

## 🎮 In-Game Commands (`/randomstack` or `/rms`)

| Command | Description |
|---|---|
| `/rms help` | Show command usage guide |
| `/rms info` | Inspect held item's current count, max stack cap, tier, meme label, and lock countdown |
| `/rms reroll` | Gacha-reroll the held item type's unified max stack size and reset its lock timer |
| `/rms duration <seconds>` | Set per-item cap lock duration live (e.g., `/rms duration 300`; `0` = session-locked) |
| `/rms rotate` | Clear all active item lock timers and immediately roll fresh caps for your inventory |
| `/rms list` | Display all enabled meme numbers with live calculated drop probabilities (%) |
| `/rms test` | Demo command: gives 5 different items with distinct caps (`114514`, `67`, `325` + 2 random rolls) |
| `/rms set <number>` | Lock held item type's max stack size to any integer (e.g., `/rms set 114514`) and sync inventory |
| `/rms fill` | Fill held item directly up to its rolled max stack size |
| `/rms add <value> <weight> <N\|R\|SR\|SSR\|UR> <label>` | Add or update a meme number live and save to JSON |
| `/rms remove <value>` | Remove a number from the random pool and save |
| `/rms chance <0..1>` | Adjust overall random-cap trigger probability live |
| `/rms tier <N\|R\|SR\|SSR\|UR> <multiplier>` | Adjust a rarity tier's weight multiplier live |
| `/rms toggle <feature>` | Toggle `master`, `lock`, `wild`, `split`, `crosscapmerge`, `unstackables`, `absurd`, `milestone`, `crit`, `drop`, or `xp` |
| `/rms reload` | Hot-reload `config/random_meme_stacks.json` without restarting |

---

## 🛠 Building & Testing From Source

Requires JDK 25 (Gradle Foojay Toolchains automatically provision JDK 17 & JDK 21 for older Minecraft targets):

```powershell
# Run core probability, config, formatter, and absurd-event JUnit 5 tests
.\gradlew.bat :core:test

# Build all 12 Minecraft versions & loaders and collect release JARs into dist/
.\build-all.ps1

# Verify structural integrity of every generated JAR
.\scripts\verify-jars.ps1
```

## 📄 License

Licensed under the [MIT License](LICENSE).
