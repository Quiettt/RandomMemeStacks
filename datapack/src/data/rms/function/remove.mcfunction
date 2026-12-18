# Macro: removes all entries matching {value:N} from storage rms:config pool
# Example: /function rms:remove {value:514114}
$data remove storage rms:config pool[{value:$(value)}]
$tellraw @s [{"text":"🗑 已从梗数池移除数字 ","color":"yellow"},{"text":"$(value)","color":"gold","bold":true}]
