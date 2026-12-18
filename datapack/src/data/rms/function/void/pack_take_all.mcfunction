# Absorbs entire slot
scoreboard players operation #absorbed rms_tmp += #scnt rms_tmp
scoreboard players operation #free rms_tmp -= #scnt rms_tmp
function rms:void/clear_slot_macro with storage rms:work pslot_arg
