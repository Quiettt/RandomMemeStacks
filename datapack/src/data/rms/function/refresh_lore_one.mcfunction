data remove storage rms:work lmeta
data modify storage rms:work lmeta set from storage rms:work lcur.components."minecraft:custom_data".rms
execute store result storage rms:work lmeta.slot int 1 run scoreboard players get #lslot rms_tmp
execute store result storage rms:work lmeta.value int 1 run data get storage rms:work lmeta.cap
execute store result score #lcap rms_tmp run data get storage rms:work lmeta.cap
execute if score #lcap rms_tmp matches ..99 run function rms:apply_to_slot with storage rms:work lmeta
execute if score #lcap rms_tmp matches 100.. run function rms:apply_to_slot_void with storage rms:work lmeta
