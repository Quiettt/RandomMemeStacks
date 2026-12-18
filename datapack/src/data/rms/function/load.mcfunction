# Random Meme Stacks Datapack - Load Hook
scoreboard objectives add rms_cfg dummy
scoreboard objectives add rms_tmp dummy
scoreboard objectives add rms_rng dummy
scoreboard objectives add rms_tick dummy
scoreboard objectives add rms_deaths deathCount
scoreboard objectives add rms_menu trigger
scoreboard objectives add rms_reroll trigger
scoreboard objectives add rms_pack trigger
scoreboard objectives add rms_unpack trigger
scoreboard objectives add rms_test trigger

# Initialize defaults only on first install (run /function rms:reset to restore defaults)
execute unless score #initialized rms_cfg matches 1 run function rms:config_defaults

# Ensure inventory scanner advancement is ready for online players
advancement revoke @a only rms:inventory_changed
advancement revoke @a only rms:hurt_entity
advancement revoke @a only rms:killed_entity
advancement revoke @a only rms:consume_item

# Greet online players
tellraw @a [{"text":"🎲 [Random Meme Stacks 数据包] ","color":"gold","bold":true},{"text":"已加载！输入 ","color":"yellow"},{"text":"/trigger rms_menu","color":"aqua","bold":true,"click_event":{"action":"run_command","command":"/trigger rms_menu"}},{"text":" 或点击 ","color":"yellow"},{"text":"[打开设置菜单]","color":"green","bold":true,"click_event":{"action":"run_command","command":"/function rms:menu"}},{"text":" / ","color":"gray"},{"text":"[一键发测试背包]","color":"light_purple","bold":true,"click_event":{"action":"run_command","command":"/function rms:test"}}]
