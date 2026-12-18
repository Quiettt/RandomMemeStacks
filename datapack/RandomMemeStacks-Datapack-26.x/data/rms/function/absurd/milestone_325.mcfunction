title @s actionbar {"text":"🎉 触发梗数彩蛋！虚空堆叠正好凑齐 325 [325玄学常数]！","color":"#55FF55","bold":true}
playsound minecraft:entity.firework_rocket.twinkle player @s ~ ~ ~ 0.8 1.25
execute if score #milestone_buffs rms_cfg matches 1 run effect give @s minecraft:luck 10 1 true
