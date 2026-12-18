# Triggered on already-rolled items in storage rms:work cur to celebrate exact meme count milestones!
execute unless score #absurd_enabled rms_cfg matches 1 run return 0
execute unless score #milestone_enabled rms_cfg matches 1 run return 0

execute store result score #mcnt rms_tmp run data get storage rms:work cur.count
scoreboard players set #mstored rms_tmp 0
execute if data storage rms:work cur.components."minecraft:custom_data".rms.stored store result score #mstored rms_tmp run data get storage rms:work cur.components."minecraft:custom_data".rms.stored
scoreboard players operation #mtotal rms_tmp = #mcnt rms_tmp
scoreboard players operation #mtotal rms_tmp += #mstored rms_tmp

# Signature meme milestones!
execute if score #mtotal rms_tmp matches 67 run return run function rms:absurd/milestone_67
execute if score #mtotal rms_tmp matches 42 run return run function rms:absurd/milestone_42
execute if score #mtotal rms_tmp matches 69 run return run function rms:absurd/milestone_69
execute if score #mtotal rms_tmp matches 99 run return run function rms:absurd/milestone_99
execute if score #mtotal rms_tmp matches 325 run return run function rms:absurd/milestone_325
execute if score #mtotal rms_tmp matches 404 run return run function rms:absurd/milestone_404
execute if score #mtotal rms_tmp matches 996 run return run function rms:absurd/milestone_996
execute if score #mtotal rms_tmp matches 114514 run return run function rms:absurd/milestone_114514
execute if score #mtotal rms_tmp matches 1919810 run return run function rms:absurd/milestone_114514
