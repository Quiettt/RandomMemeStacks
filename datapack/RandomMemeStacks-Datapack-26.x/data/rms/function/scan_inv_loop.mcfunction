# Iterates through storage rms:work inv[] from tail to head
data remove storage rms:work cur
data modify storage rms:work cur set from storage rms:work inv[-1]
data remove storage rms:work inv[-1]

# Read Slot byte into #slot rms_tmp (only roll main inventory 0..35, skip armor/offhand)
execute store result score #slot rms_tmp run data get storage rms:work cur.Slot
execute if score #slot rms_tmp matches 0..35 run function rms:check_slot_item

# Continue loop if more items remain
execute if data storage rms:work inv[0] run function rms:scan_inv_loop
