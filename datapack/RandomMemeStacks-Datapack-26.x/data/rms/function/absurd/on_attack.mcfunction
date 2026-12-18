# Triggered by advancement rms:hurt_entity - Meme Combat Crits!
advancement revoke @s only rms:hurt_entity
execute unless score #enabled rms_cfg matches 1 run return 0
execute unless score #absurd_enabled rms_cfg matches 1 run return 0

# Ultra-rare 114514 bonk (per-mille probability #oneshot_chance_pm / 1000)
execute store result score #crit_pm rms_rng run random value 1..1000
execute if score #crit_pm rms_rng <= #oneshot_chance_pm rms_cfg run return run function rms:absurd/crit_114514

# Standard meme crit (#crit_chance / 100)
execute store result score #crit_pct rms_rng run random value 1..100
execute if score #crit_pct rms_rng > #crit_chance rms_cfg run return 0

execute store result score #crit_kind rms_rng run random value 1..4
execute if score #crit_kind rms_rng matches 1 run function rms:absurd/crit_67
execute if score #crit_kind rms_rng matches 2 run function rms:absurd/crit_325
execute if score #crit_kind rms_rng matches 3 run function rms:absurd/crit_114514_mini
execute if score #crit_kind rms_rng matches 4 run function rms:absurd/crit_233
