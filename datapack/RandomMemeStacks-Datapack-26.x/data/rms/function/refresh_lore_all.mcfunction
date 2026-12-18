# Refreshes lore for all rolled items in the player's main inventory
data remove storage rms:work lore_inv
data modify storage rms:work lore_inv set from entity @s Inventory
execute if data storage rms:work lore_inv[0] run function rms:refresh_lore_loop
