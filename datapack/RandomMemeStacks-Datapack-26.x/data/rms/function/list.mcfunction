# Prints the current active meme number pool in chat
tellraw @s [{"text":"=== 🎲 Random Meme Stacks 梗数池 ===","color":"gold","bold":true}]
tellraw @s [{"text":"总触发概率: ","color":"yellow"},{"score":{"name":"#roll_chance","objective":"rms_cfg"},"color":"aqua"},{"text":"% | 纯随机概率: ","color":"yellow"},{"score":{"name":"#wild_chance","objective":"rms_cfg"},"color":"light_purple"},{"text":"% | SSR/UR倍率: ","color":"yellow"},{"score":{"name":"#ssr_boost","objective":"rms_cfg"},"color":"gold"},{"text":"%","color":"gold"}]
data remove storage rms:work list_pool
data modify storage rms:work list_pool set from storage rms:config pool
execute if data storage rms:work list_pool[0] run function rms:list_loop
