# Extracts up to 99 items from your held Void-Overstack item back into your inventory
execute unless data entity @s SelectedItem.components."minecraft:custom_data".rms.stored run return run tellraw @s {"text":"⚠ 手持物品没有虚空压缩库存！","color":"red"}
execute store result score #stored rms_tmp run data get entity @s SelectedItem.components."minecraft:custom_data".rms.stored
execute if score #stored rms_tmp matches ..0 run return run tellraw @s {"text":"ℹ 虚空压缩库存目前为 0。","color":"gray"}

scoreboard players set #pull rms_tmp 99
execute if score #pull rms_tmp > #stored rms_tmp run scoreboard players operation #pull rms_tmp = #stored rms_tmp
scoreboard players operation #stored rms_tmp -= #pull rms_tmp

execute store result score #cur_cnt rms_tmp run data get entity @s SelectedItem.count
data remove storage rms:work main_meta
data modify storage rms:work main_meta set from entity @s SelectedItem.components."minecraft:custom_data".rms
execute store result storage rms:work main_meta.stored int 1 run scoreboard players get #stored rms_tmp
execute store result storage rms:work main_meta.count int 1 run scoreboard players get #cur_cnt rms_tmp
function rms:void/update_mainhand_macro with storage rms:work main_meta

data remove storage rms:work give_arg
data modify storage rms:work give_arg.id set from entity @s SelectedItem.id
execute store result storage rms:work give_arg.pull int 1 run scoreboard players get #pull rms_tmp
function rms:void/unpack_give_macro with storage rms:work give_arg

playsound minecraft:entity.item.pickup player @s ~ ~ ~ 0.8 0.95
tellraw @s [{"text":"📤 已从虚空压缩取出 ","color":"green"},{"score":{"name":"#pull","objective":"rms_tmp"},"color":"gold","bold":true},{"text":" 个物品！（剩余压缩库存：","color":"green"},{"score":{"name":"#stored","objective":"rms_tmp"},"color":"aqua"},{"text":"）","color":"green"}]
