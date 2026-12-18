# Triggered by advancement rms:consume_item - Absurd Food Calorie Burst!
advancement revoke @s only rms:consume_item
execute unless score #enabled rms_cfg matches 1 run return 0
execute unless score #absurd_enabled rms_cfg matches 1 run return 0

execute store result score #food_roll rms_rng run random value 1..100
execute if score #food_roll rms_rng > #food_chance rms_cfg run return 0

effect give @s minecraft:saturation 1 1 true
effect give @s minecraft:speed 4 0 true
execute store result score #cal_kind rms_rng run random value 1..4
execute if score #cal_kind rms_rng matches 1 run title @s actionbar {"text":"🍔 离谱热量暴击！你刚刚摄入了 67 大卡！","color":"#55FFFF","bold":true}
execute if score #cal_kind rms_rng matches 2 run title @s actionbar {"text":"🍔 离谱热量暴击！你刚刚摄入了 325 大卡！","color":"#55FF55","bold":true}
execute if score #cal_kind rms_rng matches 3 run title @s actionbar {"text":"🍔 离谱热量暴击！你刚刚摄入了 996 大卡！","color":"red","bold":true}
execute if score #cal_kind rms_rng matches 4 run title @s actionbar {"text":"🍔 离谱热量暴击！你刚刚摄入了 114514 大卡！","color":"gold","bold":true}
