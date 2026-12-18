# Demo command: gives 5 stacks of Cobblestone with DIFFERENT caps in the same inventory!
# 1) 67 (Real 67 max_stack_size)
give @s minecraft:cobblestone[minecraft:max_stack_size=67,minecraft:custom_data={rms:{rolled:1b,cap:67,real_cap:67,stored:0,tier:"SR",label:"Six Seven / 67梗",color:"#55FFFF",flavor:"6~7~ 莫名其妙就被洗脑了",tag:"sixseven"}}] 67

# 2) 42 (Real 42 max_stack_size)
give @s minecraft:cobblestone[minecraft:max_stack_size=42,minecraft:custom_data={rms:{rolled:1b,cap:42,real_cap:42,stored:0,tier:"R",label:"宇宙终极答案",color:"#55CCFF",flavor:"生命、宇宙以及任何堆叠的终极答案",tag:"cosmic"}}] 42

# 3) 325 (Real 99 + 226 Void Compression = 325 total!)
give @s minecraft:cobblestone[minecraft:max_stack_size=99,minecraft:custom_data={rms:{rolled:1b,cap:325,real_cap:99,stored:226,tier:"SR",label:"325玄学常数",color:"#55FF55",flavor:"神秘数字 325 正在注视着你的背包",tag:"325"}}] 99

# 4) 114514 (Real 99 + 114415 Void Compression = 114,514 total!)
give @s minecraft:cobblestone[minecraft:max_stack_size=99,minecraft:custom_data={rms:{rolled:1b,cap:114514,real_cap:99,stored:114415,tier:"SSR",label:"恶臭之力",color:"#FFD700",flavor:"哼哼啊啊啊啊啊！这堆叠有味道",tag:"stink"}}] 99

# 5) One fresh unrolled stack so the scanner rolls a brand-new random cap live!
give @s minecraft:cobblestone 16

# Refresh lore on newly given demo stacks
function rms:refresh_lore_all

tellraw @s [{"text":"🎉 [测试背包] ","color":"gold","bold":true},{"text":"已发放 5 组不同堆叠上限的圆石（含真实 67、42，虚空压缩 325、114514，以及 1 组现场随机抽卡）！","color":"yellow"}]
