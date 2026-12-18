# Absorbs only remaining free space from slot
scoreboard players operation #remain rms_tmp = #scnt rms_tmp
scoreboard players operation #remain rms_tmp -= #free rms_tmp
scoreboard players operation #absorbed rms_tmp += #free rms_tmp
scoreboard players set #free rms_tmp 0
execute store result storage rms:work pslot_arg.remain int 1 run scoreboard players get #remain rms_tmp
function rms:void/set_slot_count_macro with storage rms:work pslot_arg
