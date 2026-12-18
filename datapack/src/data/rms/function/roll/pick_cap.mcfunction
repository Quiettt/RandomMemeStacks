# Picks either a Wild Chaos random cap or a weighted entry from storage rms:config pool
data remove storage rms:work chosen

# Check Wild Chaos Random probability (#wild_chance out of 100)
execute store result score #wild_roll rms_rng run random value 1..100
execute if score #wild_roll rms_rng <= #wild_chance rms_cfg run return run function rms:roll/wild_roll

# Compute total effective weight of storage rms:config pool
data remove storage rms:work scan_pool
data modify storage rms:work scan_pool set from storage rms:config pool
scoreboard players set #total_w rms_tmp 0
scoreboard players set #hundred rms_tmp 100
execute if data storage rms:work scan_pool[0] run function rms:roll/sum_weights

execute unless score #total_w rms_tmp matches 1.. run return run function rms:roll/wild_roll

# Generate weighted cursor 1..#total_w via macro
data remove storage rms:work rng_arg
execute store result storage rms:work rng_arg.max int 1 run scoreboard players get #total_w rms_tmp
function rms:roll/random_pick with storage rms:work rng_arg

# Walk pool again to find winning entry
data remove storage rms:work scan_pool
data modify storage rms:work scan_pool set from storage rms:config pool
execute if data storage rms:work scan_pool[0] run function rms:roll/find_winner
