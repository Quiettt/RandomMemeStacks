# Check milestones on already-rolled items
execute if data storage rms:work cur.components."minecraft:custom_data".rms.rolled run return run function rms:absurd/check_milestone

# Skip damageable tools/armor unless allow_unstackables == 1
execute unless score #allow_unstackables rms_cfg matches 1 if data storage rms:work cur.components."minecraft:max_damage" run return 0

# Prepare macro argument {slot:N} to test blacklist tag & vanilla unstackable items on actual slot
data remove storage rms:work slot_arg
execute store result storage rms:work slot_arg.slot int 1 run scoreboard players get #slot rms_tmp
function rms:check_slot_macro with storage rms:work slot_arg
