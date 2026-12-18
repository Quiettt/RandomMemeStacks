# Macro: /function rms:set {cap:114514} or /function rms:set {cap:67}
execute unless data entity @s SelectedItem.id run return run tellraw @s {"text":"⚠ 请先在主手拿一个物品！","color":"red"}
$scoreboard players set #set_cap rms_tmp $(cap)
execute if score #set_cap rms_tmp matches ..0 run scoreboard players set #set_cap rms_tmp 1

scoreboard players operation #real_c rms_tmp = #set_cap rms_tmp
execute if score #real_c rms_tmp matches 100.. run scoreboard players set #real_c rms_tmp 99

execute store result score #held_slot rms_tmp run data get entity @s SelectedItemSlot
data modify storage rms:work chosen set value {tier:"SSR", color:"#FFD700", label:"手动指定上限", flavor:"由玩家亲手刻下的命运数字！", tag:"none", stored:0}
execute store result storage rms:work chosen.slot int 1 run scoreboard players get #held_slot rms_tmp
execute store result storage rms:work chosen.value int 1 run scoreboard players get #set_cap rms_tmp
execute store result storage rms:work chosen.real_cap int 1 run scoreboard players get #real_c rms_tmp

execute if score #set_cap rms_tmp matches ..99 run function rms:apply_to_slot with storage rms:work chosen
execute if score #set_cap rms_tmp matches 100.. run function rms:apply_to_slot_void with storage rms:work chosen

$tellraw @s [{"text":"⚡ 已将主手物品上限设置为 ","color":"gold","bold":true},{"text":"$(cap)","color":"aqua","bold":true}]
