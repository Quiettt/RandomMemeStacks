# 🎲 Random Meme Stacks（随机梗数堆叠）

> 🌐 **语言 / Language**：**中文** | [English](README_EN.md)
>
> 📦 **纯原版数据包版（Datapack Edition）**：不想安装 Fabric / Forge / NeoForge？请前往独立的纯原版数据包姊妹仓库 👉 **[Quiettt/RandomMemeStacks-Datapack](https://github.com/Quiettt/RandomMemeStacks-Datapack)**（支持 `1.21` – `26.4.1`，开箱即用！）

一个**好玩又无厘头**的 Minecraft 多版本 × 多加载器模组！  
让每种物品的最高堆叠上限从单调的 `64` 彻底放飞成 **`114514`、`67`、`325`、`1919810`、`404`、`996`、`2077`、`65535`** 等几十种热梗数字及纯随机混沌数字——**同一种物品在设定时间内保持统一随机上限（不会在背包里分裂成一堆不同上限），不同物品各自随机、到期自动轮换**！

---

## ✨ 核心特性一览

### 1. 按物品定时锁定随机堆叠上限（核心玩法）
- **同种物品定时统一上限，不同物品各自随机**：在锁定周期内（默认 `600` 秒 / 10 分钟，可自由修改或设为 `0` 本次会话永久不变），同一背包里：
  - `圆石` 统一上限 `114,514`（`[恶臭之力]`）— 无论拾取、合成还是拆分都保持一致，绝不分裂成多个冲突上限！
  - `泥土` 统一上限 `67`（`[Six Seven / 67梗]`）
  - `橡木板` 统一上限 `325`（`[325玄学常数]`）
  - `钻石` 统一上限 `404`（`[Not Found]`）
- **到期自动轮换 & 安全同步不删物**：
  - 锁定时间到期后，该物品自动重新抽取全新随机上限，并自动将背包里同类旧堆叠同步到新上限，始终保持统一可合并；若旧堆叠里已有数量超过新上限（如原本叠了 `1000` 个，新上限抽到 `67`），会自动安全保留原有数量，**绝不删除或吞掉任何物品**。
  - Tooltip 悬停实时显示当前物品上限锁定倒计时（如 `⏳ 该物品上限锁定剩余: 08:42`）。
  - 如想切回旧版“同种物品在背包里分别有多个不同上限”的混沌模式，只需将配置中 `lockCapPerItemForDuration` 设为 `false`（或执行 `/rms toggle lock`）。
- **真·突破 64 / 99 限制，存档与联机不丢物品**：
  - **1.20.1**：内置 NBT 突破 `byte`（127）保存上限 + `FriendlyByteBuf` 扩展 `VarInt` 联机同步！
  - **1.21.1 – 26.4.1**：内置突破 `DataComponents.MAX_STACK_SIZE`（99）、`ItemStack.CODEC`（99）及容器上限！
  - **智能保护单格槽位**：盔甲栏、酿造台、唱片机等原版限 1 槽位不受破坏！
- **HUD 清晰缩放显示 & 彩色悬停信息**：
  - `114514`、`325`、`67` 自动按位数缩放整齐放进 16×16 物品格内，不会糊成一团（也支持切换为 `114.5k` 缩写模式）。
  - 鼠标悬停显示彩色稀有度、梗名、进度条 `[███░░░░░░░]` 与无厘头吐槽文案！

### 2. 无厘头梗数彩蛋全家桶（全均可单独开关与调概率）
- 🎉 **数量精准命中彩蛋（Milestone）**：背包中某组物品数量正好凑到任意梗数（如 `67`、`325`、`404`、`996`、`114514`）时，弹出炫彩横幅 + 音效 + 搞笑短时微 Buff：
  - `114514` / `1919810` → 速度 II + 发光（恶臭加速！）
  - `67` → 跳跃提升 II（6~7~ 蹦跶一下）
  - `325` → 幸运 II（325 幸运暴击）
  - `404` → 短暂隐身 3 秒（404 Stack Not Found）
  - `996` → 急迫 II（福报挖矿效率拉满！）
- 🎰 **零卡顿玄学挖掘爆率**：挖普通可堆叠方块时有概率直接爆出**单个聚合掉落物实体**（内含 `67` / `325` 等梗数个方块，绝不掉帧！）
- 💥 **无厘头梗数暴击**：攻击非 Boss 生物时有概率打出 `6.7`、`3.25`、`11.4514`、`23.3`、`67` 点梗数伤害，还有极低概率（默认 `0.2%`）触发 **`114514` 究极恶臭一击**！
- ✨ **玄学经验暴击**：获得经验时随机触发 `+67`、`+114`、`+233`、`+325`、`+666`、`+1024` 额外经验！
- 🍔 **离谱热量暴击**：吃食物时有概率触发 `114514 大卡` / `325 大卡` / `67 大卡` 饱和度与速度加成！
- 🎲 **每日幸运梗数 & 死亡离谱评分**：进服自动播报你的今日专属幸运堆叠数；阵亡时附上搞笑评分（如 `67 / 114514`）。

---

## 🧩 多版本 & 多加载器兼容矩阵

编译产物统一输出在项目根目录的 `dist/` 文件夹中，所有 JAR 均为**单文件自包含**（内置核心引擎，无需额外前置库）：

| Minecraft 版本范围 | 构建目标版本 | 加载器 | Java | 输出文件名 |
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
| `26.4` – `26.4.1` (最新) | `26.4.1` | **Fabric** | Java 25 | `random_meme_stacks-fabric-26.4.1-1.0.0.jar` |
| `26.4` – `26.4.1` (最新) | `26.4.1` | **NeoForge** | Java 25 | `random_meme_stacks-neoforge-26.4.1-1.0.0.jar` |

---

## 📦 纯原版数据包版（独立姊妹仓库）

不想装 Fabric / Forge / NeoForge？本项目已单独维护纯原版数据包版仓库：  
👉 **[https://github.com/Quiettt/RandomMemeStacks-Datapack](https://github.com/Quiettt/RandomMemeStacks-Datapack)**（[点击直接下载 Release ZIP](https://github.com/Quiettt/RandomMemeStacks-Datapack/releases)）

- 支持 Minecraft `1.21 – 1.21.4`、`1.21.5 – 1.21.11` 与 `26.1 – 26.4.1`，放入 `saves/<世界>/datapacks/` 后 `/reload` 即玩；
- 原版 `1–99` 上限原生生效，超过 `99` 的超大梗数（`325` / `114514` / `1919810`）通过虚空压缩扩容 + 自动补货实现；
- 若希望**单格直接原生突破 99 显示 `114514`** 或游玩 **`1.20.1`**，请继续使用本仓库的模组版 JAR。

---

## ⚙️ 配置文件说明 (`config/random_meme_stacks.json`)

首次启动游戏后会自动生成 `config/random_meme_stacks.json`，支持**修改后游戏内输入 `/rms reload` 立即热重载**！

关键可调项：
- **`memeNumbers`**：自定义随机池中的所有数字、权重（`weight`）、中英文梗名、吐槽文案、稀有度（`N/R/SR/SSR/UR`）、十六进制颜色与彩蛋效果标签；内置 **35 个经典梗数**（`114514`, `67`, `325`, `1919810`, `404`, `996`, `233`, `250`, `520`, `666`, `777`, `888`, `1024`, `1314`, `1337`, `2077`, `2333`, `4399`, `6480`, `8848`, `9001`, `10086`, `31415`, `65535`, `999999`, `42`, `69`, `420`, `64`, `99`, `100`, `128`, `256`, `512`, `999`）。
- **`probabilities`**：
  - `rollChance`：触发随机上限的总概率（`0.0 ~ 1.0`）
  - `tierWeightMultipliers`：一键调节 `N / R / SR / SSR / UR` 稀有度出货率倍率
  - `usePlayerLuck` & `luckInfluence`：玩家幸运属性加成
  - `pityRollsForRare`：保底抽卡计数（连续未出 SR+ 自动触发保底，设为 `0` 关闭）
  - `enableWildRandom` / `wildRandomChance` / `wildRandomMin` / `wildRandomMax` / `wildDistribution`（`LOG_UNIFORM` 或 `UNIFORM`）：按概率生成区间内的**任意纯随机整数**！
  - `globalCapMultiplier`：全局堆叠上限倍率
- **`inventory`**：
  - `lockCapPerItemForDuration`（默认 `true`）：同种物品在一段时间内保持统一随机堆叠上限，不让单个物品在背包分裂成多种上限
  - `capLockDurationSeconds`（默认 `600` 秒 / 10 分钟）：单种物品堆叠上限的锁定时长；设为 `0` 表示本次会话内一直不变（直到 `/rms rotate` 或 `/rms reroll`）
  - `syncInventoryStacksToActiveCap`（默认 `true`）：到期轮换或手动改上限时自动同步背包中该物品的所有堆叠（不删物）
  - `allowDifferentCapsInSameInventory` / `pickupNewCapRollChance` / `rerollOnSplit`（默认关闭）：仅在关闭 `lockCapPerItemForDuration` 时启用旧版同类多上限混沌模式
- **`itemFilter`**：
  - `affectStackable64` / `affectStackable16` / `affectUnstackable`（打开后连钻石剑、镐子、不死图腾都能堆到 114514！）
  - `blacklist` / `whitelist`（支持 `*` 通配符）与 `perItemOverrides`（给特定物品绑定专属固定上限或候选列表）
- **`display`**：`countDisplayMode`（`AUTO_SCALE` / `ABBREVIATE` / `VANILLA`）、`abbreviateAbove`、Tooltip 开关、语言选择
- **`absurdFeatures`**：分别调节里程碑、挖掘爆率、梗数暴击、经验暴击、食物热量、每日幸运数、死亡评分的开关和概率

---

## 🎮 游戏内指令 (`/randomstack` 或简写 `/rms`)

| 指令 | 说明 |
|---|---|
| `/rms help` | 查看完整指令帮助 |
| `/rms info` | 查看主手物品当前堆叠数、上限、稀有度、梗标签与锁定剩余时间 |
| `/rms reroll` | 抽卡！立即刷新该物品类型的统一最高堆叠数并重置锁定计时 |
| `/rms duration <秒>` | 在线设置单种物品上限锁定时长（如 `/rms duration 300`，设为 `0` 表示本次会话固定） |
| `/rms rotate` | 立即重置所有物品的锁定计时器并刷新背包内所有物品的随机上限 |
| `/rms list` | 查看当前随机池内各梗数及实时计算后的出货概率 `%` |
| `/rms test` | 一键发放 5 种不同上限的测试物品（圆石=`114514`、泥土=`67`、橡木板=`325` + 2 种随机） |
| `/rms set <数字>` | 锁定主手物品类型的最高堆叠数为任意正整数（如 `/rms set 114514`）并同步背包 |
| `/rms fill` | 直接把主手物品填满到它当前的随机上限 |
| `/rms add <数字> <权重> <稀有度> <梗名>` | 游戏内在线新增梗数并自动写回配置文件 |
| `/rms remove <数字>` | 从随机池移除指定数字并保存 |
| `/rms chance <0~1>` | 在线调整触发随机堆叠的总概率 |
| `/rms tier <N\|R\|SR\|SSR\|UR> <倍率>` | 在线调整指定稀有度的出货倍率 |
| `/rms toggle <功能名>` | 在线开关 `master` / `lock` / `wild` / `split` / `crosscapmerge` / `unstackables` / `absurd` / `milestone` / `crit` / `drop` / `xp` |
| `/rms reload` | 热重载 `config/random_meme_stacks.json` |

---

## 🛠 本地构建与测试

```powershell
# 运行核心引擎 JUnit 5 单元测试（概率分布收敛、保底、纯随机、配置持久化、格式化等）
.\gradlew.bat :core:test

# 一键编译所有版本与加载器并收集到 dist/
.\build-all.ps1
```
