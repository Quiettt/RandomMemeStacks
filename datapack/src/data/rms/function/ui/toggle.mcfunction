# Macro: toggles a 0/1 scoreboard config key and refreshes menu
$execute if score $(key) rms_cfg matches 1 run return run function rms:ui/set_zero {key:"$(key)"}
$scoreboard players set $(key) rms_cfg 1
function rms:menu
