title @s actionbar {"text":"🎉 触发梗数彩蛋！背包堆叠正好凑齐 67 [Six Seven / 67梗]！","color":"#55FFFF","bold":true}
playsound minecraft:entity.experience_orb.pickup player @s ~ ~ ~ 0.8 1.35
execute if score #milestone_buffs rms_cfg matches 1 run effect give @s minecraft:jump_boost 5 1 true
