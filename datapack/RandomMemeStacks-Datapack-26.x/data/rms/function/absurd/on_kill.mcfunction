# Triggered by advancement rms:killed_entity - Meme XP Bonus!
advancement revoke @s only rms:killed_entity
execute unless score #enabled rms_cfg matches 1 run return 0
execute unless score #absurd_enabled rms_cfg matches 1 run return 0

execute store result score #xp_roll rms_rng run random value 1..100
execute if score #xp_roll rms_rng > #xp_chance rms_cfg run return 0

execute store result score #xp_kind rms_rng run random value 1..5
execute if score #xp_kind rms_rng matches 1 run xp add @s 67 points
execute if score #xp_kind rms_rng matches 1 run title @s actionbar {"text":"✨ 玄学经验暴击！额外获得 +67 点梗数经验！","color":"green","bold":true}
execute if score #xp_kind rms_rng matches 2 run xp add @s 114 points
execute if score #xp_kind rms_rng matches 2 run title @s actionbar {"text":"✨ 玄学经验暴击！额外获得 +114 点梗数经验！","color":"gold","bold":true}
execute if score #xp_kind rms_rng matches 3 run xp add @s 233 points
execute if score #xp_kind rms_rng matches 3 run title @s actionbar {"text":"✨ 玄学经验暴击！额外获得 +233 点梗数经验！","color":"yellow","bold":true}
execute if score #xp_kind rms_rng matches 4 run xp add @s 325 points
execute if score #xp_kind rms_rng matches 4 run title @s actionbar {"text":"✨ 玄学经验暴击！额外获得 +325 点梗数经验！","color":"#55FF55","bold":true}
execute if score #xp_kind rms_rng matches 5 run xp add @s 666 points
execute if score #xp_kind rms_rng matches 5 run title @s actionbar {"text":"✨ 玄学经验暴击！额外获得 +666 点梗数经验！","color":"aqua","bold":true}
playsound minecraft:entity.experience_orb.pickup player @s ~ ~ ~ 0.8 1.3
