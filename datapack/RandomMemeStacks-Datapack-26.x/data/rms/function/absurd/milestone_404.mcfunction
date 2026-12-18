title @s actionbar {"text":"🎉 404 Stack Not Found！你短暂隐身了 3 秒！","color":"#FF5555","bold":true}
playsound minecraft:entity.enderman.teleport player @s ~ ~ ~ 0.7 1.3
execute if score #milestone_buffs rms_cfg matches 1 run effect give @s minecraft:invisibility 3 0 true
