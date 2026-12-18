data remove storage rms:work lcur
data modify storage rms:work lcur set from storage rms:work lore_inv[-1]
data remove storage rms:work lore_inv[-1]

execute store result score #lslot rms_tmp run data get storage rms:work lcur.Slot
execute if score #lslot rms_tmp matches 0..35 if data storage rms:work lcur.components."minecraft:custom_data".rms.rolled run function rms:refresh_lore_one

execute if data storage rms:work lore_inv[0] run function rms:refresh_lore_loop
