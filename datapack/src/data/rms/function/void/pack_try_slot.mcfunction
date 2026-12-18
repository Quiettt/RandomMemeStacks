# Checks if pcur has exact same item id and is safe to absorb
data modify storage rms:work id_cmp set from storage rms:work pack.id
execute store success score #id_diff rms_tmp run data modify storage rms:work id_cmp set from storage rms:work pcur.id
execute if score #id_diff rms_tmp matches 1 run return 0

# Skip slots that themselves hold compressed void items or enchantments
execute store result score #other_stored rms_tmp run data get storage rms:work pcur.components."minecraft:custom_data".rms.stored
execute if score #other_stored rms_tmp matches 1.. run return 0
execute if data storage rms:work pcur.components."minecraft:enchantments" run return 0

execute store result score #scnt rms_tmp run data get storage rms:work pcur.count
execute if score #scnt rms_tmp matches ..0 run return 0

data remove storage rms:work pslot_arg
execute store result storage rms:work pslot_arg.slot int 1 run scoreboard players get #pslot rms_tmp

execute if score #scnt rms_tmp <= #free rms_tmp run return run function rms:void/pack_take_all
function rms:void/pack_take_partial
