# Gacha-rerolls the held item's max stack cap!
execute unless data entity @s SelectedItem.id run return run tellraw @s {"text":"⚠ 请先在主手拿一个物品！","color":"red"}
execute if items entity @s weapon.mainhand #rms:blacklist run return run tellraw @s {"text":"⚠ 潜影盒与收纳袋已被黑名单保护！","color":"red"}
execute unless score #allow_unstackables rms_cfg matches 1 if items entity @s weapon.mainhand *[minecraft:max_stack_size=1] unless data entity @s SelectedItem.components."minecraft:custom_data".rms.rolled run return run tellraw @s {"text":"⚠ 不可堆叠物品默认不参与抽卡（可在 /function rms:menu 中开启）！","color":"yellow"}

# Preserve any existing void stored balance
scoreboard players set #prev_stored rms_tmp 0
execute if data entity @s SelectedItem.components."minecraft:custom_data".rms.stored store result score #prev_stored rms_tmp run data get entity @s SelectedItem.components."minecraft:custom_data".rms.stored

execute store result score #held_slot rms_tmp run data get entity @s SelectedItemSlot
function rms:roll/pick_cap
execute unless data storage rms:work chosen.real_cap run return 0

execute store result storage rms:work chosen.slot int 1 run scoreboard players get #held_slot rms_tmp
execute store result storage rms:work chosen.stored int 1 run scoreboard players get #prev_stored rms_tmp
execute store result score #disp_cap rms_tmp run data get storage rms:work chosen.value
execute if score #disp_cap rms_tmp matches ..99 run function rms:apply_to_slot with storage rms:work chosen
execute if score #disp_cap rms_tmp matches 100.. run function rms:apply_to_slot_void with storage rms:work chosen

function rms:reroll_notify with storage rms:work chosen
