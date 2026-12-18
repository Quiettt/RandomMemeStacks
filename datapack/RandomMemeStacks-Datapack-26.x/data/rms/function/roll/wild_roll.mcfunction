# Rolls a pure random integer between #wild_min and #wild_max (clamped 1..99 for real vanilla cap)
data remove storage rms:work wild_arg
scoreboard players operation #wmin rms_tmp = #wild_min rms_cfg
scoreboard players operation #wmax rms_tmp = #wild_max rms_cfg
execute if score #wmin rms_tmp matches ..0 run scoreboard players set #wmin rms_tmp 1
execute if score #wmax rms_tmp matches 100.. run scoreboard players set #wmax rms_tmp 99
execute if score #wmin rms_tmp > #wmax rms_tmp run scoreboard players operation #wmin rms_tmp = #wmax rms_tmp

execute store result storage rms:work wild_arg.min int 1 run scoreboard players get #wmin rms_tmp
execute store result storage rms:work wild_arg.max int 1 run scoreboard players get #wmax rms_tmp
function rms:roll/wild_macro with storage rms:work wild_arg

data modify storage rms:work chosen set value {tier:"WILD", color:"#CC88FF", label:"纯随机混沌数", flavor:"从混沌虚空中随机抽出的神秘数字！", tag:"wild"}
execute store result storage rms:work chosen.value int 1 run scoreboard players get #wild_val rms_rng
execute store result storage rms:work chosen.real_cap int 1 run scoreboard players get #wild_val rms_rng
