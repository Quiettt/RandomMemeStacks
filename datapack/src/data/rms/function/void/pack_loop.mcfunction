# Scans inventory slots for items matching storage rms:work pack.id to absorb into void storage
execute if score #free rms_tmp matches ..0 run return 0

data remove storage rms:work pcur
data modify storage rms:work pcur set from storage rms:work pack.inv[-1]
data remove storage rms:work pack.inv[-1]

execute store result score #pslot rms_tmp run data get storage rms:work pcur.Slot
# Only absorb from main inventory 0..35, skipping held slot
execute if score #pslot rms_tmp matches 0..35 unless score #pslot rms_tmp = #held_slot rms_tmp run function rms:void/pack_try_slot

execute if score #free rms_tmp matches 1.. if data storage rms:work pack.inv[0] run function rms:void/pack_loop
