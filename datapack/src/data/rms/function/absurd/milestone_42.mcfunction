title @s actionbar {"text":"🎉 触发梗数彩蛋！背包堆叠正好凑齐 42 [宇宙终极答案]！","color":"#55CCFF","bold":true}
playsound minecraft:entity.experience_orb.pickup player @s ~ ~ ~ 0.8 1.2
execute if score #milestone_buffs rms_cfg matches 1 run effect give @s minecraft:luck 8 0 true
