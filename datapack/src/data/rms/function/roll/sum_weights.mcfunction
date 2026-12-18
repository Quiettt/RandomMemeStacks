# Sums effective weights of storage rms:work scan_pool (applying #ssr_boost to SSR/UR)
data remove storage rms:work w_cur
data modify storage rms:work w_cur set from storage rms:work scan_pool[-1]
data remove storage rms:work scan_pool[-1]

execute store result score #w rms_tmp run data get storage rms:work w_cur.weight
execute if data storage rms:work w_cur{tier:"SSR"} run scoreboard players operation #w rms_tmp *= #ssr_boost rms_cfg
execute if data storage rms:work w_cur{tier:"SSR"} run scoreboard players operation #w rms_tmp /= #hundred rms_tmp
execute if data storage rms:work w_cur{tier:"UR"} run scoreboard players operation #w rms_tmp *= #ssr_boost rms_cfg
execute if data storage rms:work w_cur{tier:"UR"} run scoreboard players operation #w rms_tmp /= #hundred rms_tmp
execute if score #w rms_tmp matches ..0 run scoreboard players set #w rms_tmp 1
scoreboard players operation #total_w rms_tmp += #w rms_tmp

execute if data storage rms:work scan_pool[0] run function rms:roll/sum_weights
