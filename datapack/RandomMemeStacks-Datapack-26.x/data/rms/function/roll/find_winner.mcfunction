# Walks storage rms:work scan_pool to select the weighted winner into storage rms:work chosen
data remove storage rms:work w_cur
data modify storage rms:work w_cur set from storage rms:work scan_pool[-1]
data remove storage rms:work scan_pool[-1]

execute store result score #w rms_tmp run data get storage rms:work w_cur.weight
execute if data storage rms:work w_cur{tier:"SSR"} run scoreboard players operation #w rms_tmp *= #ssr_boost rms_cfg
execute if data storage rms:work w_cur{tier:"SSR"} run scoreboard players operation #w rms_tmp /= #hundred rms_tmp
execute if data storage rms:work w_cur{tier:"UR"} run scoreboard players operation #w rms_tmp *= #ssr_boost rms_cfg
execute if data storage rms:work w_cur{tier:"UR"} run scoreboard players operation #w rms_tmp /= #hundred rms_tmp
execute if score #w rms_tmp matches ..0 run scoreboard players set #w rms_tmp 1

scoreboard players operation #pick rms_rng -= #w rms_tmp
execute if score #pick rms_rng matches ..0 run return run data modify storage rms:work chosen set from storage rms:work w_cur

execute if data storage rms:work scan_pool[0] run function rms:roll/find_winner
# Fallback if rounding left cursor > 0
execute unless data storage rms:work chosen.value run data modify storage rms:work chosen set from storage rms:work w_cur
