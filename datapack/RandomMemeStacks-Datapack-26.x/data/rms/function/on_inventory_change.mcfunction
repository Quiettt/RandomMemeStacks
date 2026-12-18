# Triggered by advancement rms:inventory_changed (zero per-tick inventory lag!)
advancement revoke @s only rms:inventory_changed
execute unless score #enabled rms_cfg matches 1 run return 0

data remove storage rms:work inv
data modify storage rms:work inv set from entity @s Inventory
execute if data storage rms:work inv[0] run function rms:scan_inv_loop
