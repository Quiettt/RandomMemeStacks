title @s actionbar {"text":"🎉 触发 996 福报彩蛋！挖矿效率拉满！","color":"#CC2222","bold":true}
playsound minecraft:block.anvil.use player @s ~ ~ ~ 0.5 1.5
execute if score #milestone_buffs rms_cfg matches 1 run effect give @s minecraft:haste 6 1 true
