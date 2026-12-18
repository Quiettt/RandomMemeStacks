# Macro: prints one entry from the meme pool
$tellraw @s [{"text":"  • ","color":"dark_gray"},{"text":"$(value) ","color":"$(color)","bold":true},{"text":"[$(label)] ($(tier)) ","color":"$(color)"},{"text":"实体上限=$(real_cap) 权重=$(weight)","color":"gray"}]
