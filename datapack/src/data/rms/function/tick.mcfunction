# Tick loop - lightweight trigger dispatch, death score, and auto-refill
scoreboard players add #clock rms_tick 1
execute if score #clock rms_tick matches 20.. run scoreboard players set #clock rms_tick 0

# Enable self-service triggers for all players
scoreboard players enable @a rms_menu
scoreboard players enable @a rms_reroll
scoreboard players enable @a rms_pack
scoreboard players enable @a rms_unpack
scoreboard players enable @a rms_test

execute as @a run function rms:player_tick
