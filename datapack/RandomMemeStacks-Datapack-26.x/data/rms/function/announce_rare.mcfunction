# Macro: announces SSR / UR rolls with actionbar & chime
$title @s actionbar {"text":"✨ [$(tier)] 你的物品觉醒了 $(value) 堆叠上限 [$(label)]！","color":"$(color)","bold":true}
execute if data storage rms:work chosen{tier:"UR"} run playsound minecraft:entity.player.levelup player @s ~ ~ ~ 0.7 1.25
execute unless data storage rms:work chosen{tier:"UR"} run playsound minecraft:entity.firework_rocket.twinkle player @s ~ ~ ~ 0.7 1.1
