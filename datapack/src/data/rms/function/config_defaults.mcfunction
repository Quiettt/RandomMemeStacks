# ==============================================================================
# Random Meme Stacks 数据包配置文件 (可直接用记事本编辑后在游戏内输入 /reload 生效！)
# Editable Config File - Modify probabilities or meme numbers below, then /function rms:reset
# ==============================================================================

# 1. 概率与功能开关设置 (Scoreboard Config Values)
# #enabled: 总开关 (1=开, 0=关)
scoreboard players set #enabled rms_cfg 1
# #roll_chance: 触发随机堆叠上限的总概率 (0 ~ 100%)
scoreboard players set #roll_chance rms_cfg 100
# #wild_chance: 纯随机混沌数字模式概率 (0 ~ 100%，在 #wild_min ~ #wild_max 之间随机)
scoreboard players set #wild_chance rms_cfg 15
scoreboard players set #wild_min rms_cfg 2
scoreboard players set #wild_max rms_cfg 99
# #ssr_boost: SSR/UR 稀有度权重百分比倍率 (100 = 1.0x，200 = 2.0x，50 = 0.5x)
scoreboard players set #ssr_boost rms_cfg 100
# #allow_unstackables: 是否允许原本不可堆叠的物品(剑/镐等)也随机堆叠 (0=关, 1=开)
scoreboard players set #allow_unstackables rms_cfg 0
# #auto_refill: 持有虚空压缩物品(如 114514/325)数量<64时是否自动从虚空库存补货 (1=开, 0=关)
scoreboard players set #auto_refill rms_cfg 1

# 2. 无厘头梗数彩蛋开关与概率 (Absurd Easter Eggs)
scoreboard players set #absurd_enabled rms_cfg 1
scoreboard players set #milestone_enabled rms_cfg 1
scoreboard players set #milestone_buffs rms_cfg 1
# #crit_chance: 攻击命中时触发梗数暴击的概率 (0 ~ 100%，默认 8%)
scoreboard players set #crit_chance rms_cfg 8
# #oneshot_chance_pm: 攻击触发 114514 究极恶臭一击的千分比概率 (默认 2 = 0.2%)
scoreboard players set #oneshot_chance_pm rms_cfg 2
# #xp_chance: 击杀生物触发玄学梗数经验暴击的概率 (0 ~ 100%，默认 12%)
scoreboard players set #xp_chance rms_cfg 12
# #food_chance: 吃食物触发离谱热量暴击的概率 (0 ~ 100%，默认 10%)
scoreboard players set #food_chance rms_cfg 10
# #death_rating: 死亡时发送搞笑生存评分 (1=开, 0=关)
scoreboard players set #death_rating rms_cfg 1

# 3. 梗数随机池 (可随意增删条目！real_cap 为纯原版单格实体上限 1~99，超过 99 的数字自动开启虚空压缩堆叠至 value！)
data modify storage rms:config pool set value [ \
  {value:114514, real_cap:99, weight:14, tier:"SSR", color:"#FFD700", label:"恶臭之力", flavor:"哼哼啊啊啊啊啊！这堆叠有味道", tag:"stink"}, \
  {value:67, real_cap:67, weight:26, tier:"SR", color:"#55FFFF", label:"Six Seven / 67梗", flavor:"6~7~ 莫名其妙就被洗脑了", tag:"sixseven"}, \
  {value:325, real_cap:99, weight:22, tier:"SR", color:"#55FF55", label:"325玄学常数", flavor:"神秘数字 325 正在注视着你的背包", tag:"325"}, \
  {value:1919810, real_cap:99, weight:4, tier:"UR", color:"#FF3366", label:"究极恶臭", flavor:"传说级上限！全服都能闻到的史诗神抽", tag:"stink"}, \
  {value:999999, real_cap:99, weight:4, tier:"UR", color:"#FF00FF", label:"百万差一", flavor:"就差 1 个到一百万，气不气？", tag:"jackpot"}, \
  {value:64, real_cap:64, weight:10, tier:"N", color:"#FFFFFF", label:"原版老实人", flavor:"在一群离谱数字里显得格格不入", tag:"none"}, \
  {value:42, real_cap:42, weight:14, tier:"R", color:"#55CCFF", label:"宇宙终极答案", flavor:"生命、宇宙以及任何堆叠的终极答案", tag:"cosmic"}, \
  {value:69, real_cap:69, weight:14, tier:"R", color:"#FF77CC", label:"Nice", flavor:"懂得都懂，微笑就完事了", tag:"nice"}, \
  {value:99, real_cap:99, weight:12, tier:"N", color:"#CCCCCC", label:"原版天花板", flavor:"差一点就凑整，专治强迫症", tag:"none"}, \
  {value:88, real_cap:88, weight:14, tier:"R", color:"#FFCC00", label:"发发双喜", flavor:"实体双八，顺顺利利", tag:"jackpot"}, \
  {value:77, real_cap:77, weight:14, tier:"R", color:"#FFD700", label:"双七小奖", flavor:"叮叮！背包老虎机小奖！", tag:"jackpot"}, \
  {value:66, real_cap:66, weight:14, tier:"R", color:"#FFAA00", label:"老铁66", flavor:"666 迷你精简版", tag:"jackpot"}, \
  {value:52, real_cap:52, weight:12, tier:"R", color:"#FF88BB", label:"520青春版", flavor:"少了零但爱意不减", tag:"love"}, \
  {value:32, real_cap:32, weight:10, tier:"N", color:"#AAFFAA", label:"半组打折", flavor:"策划悄悄给你砍了一半上限", tag:"none"}, \
  {value:25, real_cap:25, weight:10, tier:"R", color:"#FF6666", label:"二百五十分之一", flavor:"有点离谱但不多", tag:"goof"}, \
  {value:23, real_cap:23, weight:12, tier:"R", color:"#FFFF55", label:"233简写版", flavor:"哈半声也是笑", tag:"laugh"}, \
  {value:14, real_cap:14, weight:8, tier:"R", color:"#FFD700", label:"114514碎片", flavor:"似乎散发着微弱的气味", tag:"stink"}, \
  {value:233, real_cap:99, weight:16, tier:"R", color:"#FFFF55", label:"23333大笑", flavor:"哈哈哈这个物品栏笑死我了", tag:"laugh"}, \
  {value:250, real_cap:99, weight:12, tier:"R", color:"#FF6666", label:"二百五", flavor:"你背包里这格有点不太聪明的亚子", tag:"goof"}, \
  {value:404, real_cap:99, weight:16, tier:"SR", color:"#FF5555", label:"404 Not Found", flavor:"警告：该物品的堆叠上限未找到", tag:"404"}, \
  {value:420, real_cap:99, weight:12, tier:"R", color:"#55FF77", label:"灵魂飘逸", flavor:"松弛感拉满的神秘堆叠", tag:"chill"}, \
  {value:520, real_cap:99, weight:14, tier:"SR", color:"#FF88BB", label:"我爱你", flavor:"这组方块正在对你疯狂表白", tag:"love"}, \
  {value:666, real_cap:99, weight:15, tier:"SR", color:"#FFAA00", label:"老铁666", flavor:"这波操作简直 666 啊老铁", tag:"jackpot"}, \
  {value:777, real_cap:99, weight:14, tier:"SR", color:"#FFD700", label:"头奖 Jackpot", flavor:"叮叮叮！背包老虎机中大奖了！", tag:"jackpot"}, \
  {value:888, real_cap:99, weight:14, tier:"SR", color:"#FFCC00", label:"发发发暴富", flavor:"恭喜发财，方块拿来！", tag:"jackpot"}, \
  {value:996, real_cap:99, weight:14, tier:"SR", color:"#CC2222", label:"福报加班", flavor:"早九晚九一周六天，挖矿也是福报", tag:"996"}, \
  {value:1024, real_cap:99, weight:14, tier:"SR", color:"#00FF88", label:"程序员节 / 1KB", flavor:"写 Bug 与修 Bug 之间的完美平衡", tag:"geek"}, \
  {value:1314, real_cap:99, weight:10, tier:"SR", color:"#FF99DD", label:"一生一世", flavor:"和这组泥土绑定一生一世", tag:"love"}, \
  {value:1337, real_cap:99, weight:11, tier:"SR", color:"#33FF55", label:"Leet 黑客", flavor:"黑客帝国指定专用物品栏", tag:"geek"}, \
  {value:2077, real_cap:99, weight:10, tier:"SSR", color:"#FCE300", label:"赛博朋克", flavor:"醒醒武士，我们还有一背包方块要烧", tag:"cyber"}, \
  {value:4399, real_cap:99, weight:10, tier:"SSR", color:"#FF8800", label:"童年小游戏", flavor:"双人森林冰火人 DNA 动了", tag:"nostalgia"}, \
  {value:6480, real_cap:99, weight:9, tier:"SSR", color:"#FFD700", label:"一单648", flavor:"氪金大佬的钞能力堆叠", tag:"jackpot"}, \
  {value:8848, real_cap:99, weight:9, tier:"SSR", color:"#FFAA22", label:"珠峰钛金", flavor:"钛金物品栏，成功人士的选择", tag:"peak"}, \
  {value:9001, real_cap:99, weight:9, tier:"SSR", color:"#FF6600", label:"战斗力破九千", flavor:"战力探测器当场炸裂！", tag:"over9000"}, \
  {value:10086, real_cap:99, weight:8, tier:"SSR", color:"#33AAFF", label:"移动客服", flavor:"您好，您的话费(方块)余额充足", tag:"phone"}, \
  {value:31415, real_cap:99, weight:8, tier:"SSR", color:"#CC88FF", label:"圆周率派 π", flavor:"无限不循环的离谱堆叠美学", tag:"cosmic"}, \
  {value:65535, real_cap:99, weight:8, tier:"SSR", color:"#00FFFF", label:"16位满溢", flavor:"再多一个就要整数回绕啦！", tag:"geek"} \
]

scoreboard players set #initialized rms_cfg 1
