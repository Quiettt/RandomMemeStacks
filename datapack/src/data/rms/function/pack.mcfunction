# Compresses matching items from your inventory into your held Void-Overstack item (e.g. 325, 114514, 1919810)
execute unless data entity @s SelectedItem.components."minecraft:custom_data".rms.cap run return run tellraw @s {"text":"⚠ 请先手持一个带有随机上限的物品！","color":"red"}

execute store result score #cap rms_tmp run data get entity @s SelectedItem.components."minecraft:custom_data".rms.cap
execute if score #cap rms_tmp matches ..99 run return run tellraw @s {"text":"ℹ 该物品的堆叠上限 <= 99，已直接原生生效，无需虚空压缩！","color":"yellow"}

execute store result score #cur_cnt rms_tmp run data get entity @s SelectedItem.count
execute store result score #stored rms_tmp run data get entity @s SelectedItem.components."minecraft:custom_data".rms.stored
execute store result score #held_slot rms_tmp run data get entity @s SelectedItemSlot

# Free space = cap - cur_cnt - stored
scoreboard players operation #free rms_tmp = #cap rms_tmp
scoreboard players operation #free rms_tmp -= #cur_cnt rms_tmp
scoreboard players operation #free rms_tmp -= #stored rms_tmp
execute if score #free rms_tmp matches ..0 run return run tellraw @s {"text":"✅ 该物品的虚空堆叠已经装满啦！","color":"green"}

scoreboard players set #absorbed rms_tmp 0
data remove storage rms:work pack
data modify storage rms:work pack.id set from entity @s SelectedItem.id
data modify storage rms:work pack.inv set from entity @s Inventory

execute if data storage rms:work pack.inv[0] run function rms:void/pack_loop

execute if score #absorbed rms_tmp matches ..0 run return run tellraw @s {"text":"ℹ 背包里没有其他可吸入的同类普通物品。","color":"gray"}

scoreboard players operation #stored rms_tmp += #absorbed rms_tmp
scoreboard players operation #total_now rms_tmp = #cur_cnt rms_tmp
scoreboard players operation #total_now rms_tmp += #stored rms_tmp

# Update mainhand custom_data & lore via macro
data remove storage rms:work main_meta
data modify storage rms:work main_meta set from entity @s SelectedItem.components."minecraft:custom_data".rms
execute store result storage rms:work main_meta.stored int 1 run scoreboard players get #stored rms_tmp
execute store result storage rms:work main_meta.count int 1 run scoreboard players get #cur_cnt rms_tmp
function rms:void/update_mainhand_macro with storage rms:work main_meta

playsound minecraft:entity.item.pickup player @s ~ ~ ~ 0.8 1.4
tellraw @s [{"text":"📦 虚空压缩成功！吸入 +","color":"aqua","bold":true},{"score":{"name":"#absorbed","objective":"rms_tmp"},"color":"gold"},{"text":" 个同类物品 → 当前总堆叠 ","color":"aqua"},{"score":{"name":"#total_now","objective":"rms_tmp"},"color":"green","bold":true},{"text":" / ","color":"gray"},{"score":{"name":"#cap","objective":"rms_tmp"},"color":"gold"}]
