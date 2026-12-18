# Macro: adjusts a scoreboard config key by delta, clamped to [min, max], and refreshes menu
$scoreboard players add $(key) rms_cfg $(delta)
$execute if score $(key) rms_cfg matches ..$(min) run scoreboard players set $(key) rms_cfg $(min)
$execute if score $(key) rms_cfg matches $(max).. run scoreboard players set $(key) rms_cfg $(max)
function rms:menu
