# Macro: checks item blacklist and rolls a random cap for container.$(slot)
$execute if items entity @s container.$(slot) #rms:blacklist run return 0
# Skip inherently unstackable items (tools/potions/buckets/beds/etc.) unless allow_unstackables=1
$execute unless score #allow_unstackables rms_cfg matches 1 if items entity @s container.$(slot) *[minecraft:max_stack_size=1] run return 0

# Roll overall trigger probability #roll_chance (0..100%)
execute store result score #chance_roll rms_rng run random value 1..100
execute if score #chance_roll rms_rng > #roll_chance rms_cfg run return 0

# Roll a meme or wild-random cap into storage rms:work chosen
function rms:roll/pick_cap
execute unless data storage rms:work chosen.real_cap run return 0

# Inject target slot & initial stored=0 into chosen and apply!
$data modify storage rms:work chosen.slot set value $(slot)
data modify storage rms:work chosen.stored set value 0

execute store result score #disp_cap rms_tmp run data get storage rms:work chosen.value
execute if score #disp_cap rms_tmp matches ..99 run function rms:apply_to_slot with storage rms:work chosen
execute if score #disp_cap rms_tmp matches 100.. run function rms:apply_to_slot_void with storage rms:work chosen

# Rare SSR / UR celebration
execute if data storage rms:work chosen{tier:"SSR"} run function rms:announce_rare with storage rms:work chosen
execute if data storage rms:work chosen{tier:"UR"} run function rms:announce_rare with storage rms:work chosen
