# Macro: announces reroll outcome
$tellraw @s [{"text":"🎰 抽卡成功！新的堆叠上限: ","color":"gold","bold":true},{"text":"$(value) ","color":"$(color)","bold":true},{"text":"[$(label)] ($(tier))","color":"$(color)"}]
playsound minecraft:entity.experience_orb.pickup player @s ~ ~ ~ 0.8 1.25
