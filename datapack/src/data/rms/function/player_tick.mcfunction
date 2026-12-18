# Per-player lightweight tick handler
execute if score @s rms_menu matches 1.. run function rms:trigger/menu
execute if score @s rms_reroll matches 1.. run function rms:trigger/reroll
execute if score @s rms_pack matches 1.. run function rms:trigger/pack
execute if score @s rms_unpack matches 1.. run function rms:trigger/unpack
execute if score @s rms_test matches 1.. run function rms:trigger/test

# Death meme score easter egg
execute if score @s rms_deaths matches 1.. run function rms:absurd/on_death

# Auto-refill held Void-Overstack item (114514/325/etc.) every 5 ticks
execute if score #enabled rms_cfg matches 1 if score #auto_refill rms_cfg matches 1 if score #clock rms_tick matches 0 run function rms:void/auto_refill_check
execute if score #enabled rms_cfg matches 1 if score #auto_refill rms_cfg matches 1 if score #clock rms_tick matches 5 run function rms:void/auto_refill_check
execute if score #enabled rms_cfg matches 1 if score #auto_refill rms_cfg matches 1 if score #clock rms_tick matches 10 run function rms:void/auto_refill_check
execute if score #enabled rms_cfg matches 1 if score #auto_refill rms_cfg matches 1 if score #clock rms_tick matches 15 run function rms:void/auto_refill_check
