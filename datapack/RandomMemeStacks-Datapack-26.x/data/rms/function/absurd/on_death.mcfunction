# Triggered on death count >= 1 - Funny Meme Death Score!
scoreboard players set @s rms_deaths 0
execute unless score #enabled rms_cfg matches 1 run return 0
execute unless score #absurd_enabled rms_cfg matches 1 run return 0
execute unless score #death_rating rms_cfg matches 1 run return 0

execute store result score #d_kind rms_rng run random value 1..5
execute if score #d_kind rms_rng matches 1 run tellraw @s {"text":"💀 本次生存离谱评分：67 / 114514（差一点就 325 了！）","color":"yellow"}
execute if score #d_kind rms_rng matches 2 run tellraw @s {"text":"💀 本次生存离谱评分：325 / 114514（玄学发挥稳定！）","color":"yellow"}
execute if score #d_kind rms_rng matches 3 run tellraw @s {"text":"💀 本次生存离谱评分：404 / 114514（生命值 Not Found）","color":"yellow"}
execute if score #d_kind rms_rng matches 4 run tellraw @s {"text":"💀 本次生存离谱评分：250 / 114514（下次再接再厉！）","color":"yellow"}
execute if score #d_kind rms_rng matches 5 run tellraw @s {"text":"💀 本次生存离谱评分：114514 / 1919810（史诗级寄法！）","color":"gold"}
