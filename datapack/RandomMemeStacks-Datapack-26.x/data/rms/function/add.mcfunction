# Macro: adds a new custom meme number to storage rms:config pool live!
# Example: /function rms:add {value:514114,weight:15,tier:"SSR",color:"#FFD700",label:"反转恶臭",flavor:"反转恶臭之力",tag:"stink"}
$scoreboard players set #add_val rms_tmp $(value)
scoreboard players operation #add_real rms_tmp = #add_val rms_tmp
execute if score #add_real rms_tmp matches ..0 run scoreboard players set #add_real rms_tmp 1
execute if score #add_real rms_tmp matches 100.. run scoreboard players set #add_real rms_tmp 99

$data modify storage rms:work new_entry set value {value:$(value), weight:$(weight), tier:"$(tier)", color:"$(color)", label:"$(label)", flavor:"$(flavor)", tag:"$(tag)"}
execute store result storage rms:work new_entry.real_cap int 1 run scoreboard players get #add_real rms_tmp
data modify storage rms:config pool append from storage rms:work new_entry

$tellraw @s [{"text":"✅ 已新增自定义梗数 ","color":"green","bold":true},{"text":"$(value) [$(label)] ($(tier)) ","color":"$(color)","bold":true},{"text":"(权重=$(weight))","color":"gray"}]
