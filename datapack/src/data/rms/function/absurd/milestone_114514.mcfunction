title @s actionbar {"text":"🌟 [传说彩蛋] 虚空堆叠达成 114514 / 1919810 恶臭之力觉醒！","color":"#FFD700","bold":true}
playsound minecraft:entity.player.levelup player @s ~ ~ ~ 0.9 1.2
execute if score #milestone_buffs rms_cfg matches 1 run effect give @s minecraft:speed 6 1 true
execute if score #milestone_buffs rms_cfg matches 1 run effect give @s minecraft:glowing 6 0 true
