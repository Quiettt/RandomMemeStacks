# Auto-refills held Void-Overstack item seamlessly when count < 64 and stored > 0
execute unless data entity @s SelectedItem.components."minecraft:custom_data".rms.stored run return 0
execute store result score #stored rms_tmp run data get entity @s SelectedItem.components."minecraft:custom_data".rms.stored
execute if score #stored rms_tmp matches ..0 run return 0

execute store result score #cur_cnt rms_tmp run data get entity @s SelectedItem.count
execute if score #cur_cnt rms_tmp matches 64.. run return 0

# need = 99 - cur_cnt; take = min(need, stored)
scoreboard players set #need rms_tmp 99
scoreboard players operation #need rms_tmp -= #cur_cnt rms_tmp
scoreboard players operation #take rms_tmp = #need rms_tmp
execute if score #take rms_tmp > #stored rms_tmp run scoreboard players operation #take rms_tmp = #stored rms_tmp

scoreboard players operation #cur_cnt rms_tmp += #take rms_tmp
scoreboard players operation #stored rms_tmp -= #take rms_tmp

data remove storage rms:work main_meta
data modify storage rms:work main_meta set from entity @s SelectedItem.components."minecraft:custom_data".rms
execute store result storage rms:work main_meta.stored int 1 run scoreboard players get #stored rms_tmp
execute store result storage rms:work main_meta.count int 1 run scoreboard players get #cur_cnt rms_tmp
function rms:void/update_mainhand_macro with storage rms:work main_meta
