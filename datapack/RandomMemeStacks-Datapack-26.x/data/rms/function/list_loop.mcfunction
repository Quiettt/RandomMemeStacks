data remove storage rms:work litem
data modify storage rms:work litem set from storage rms:work list_pool[0]
data remove storage rms:work list_pool[0]
function rms:list_row with storage rms:work litem
execute if data storage rms:work list_pool[0] run function rms:list_loop
