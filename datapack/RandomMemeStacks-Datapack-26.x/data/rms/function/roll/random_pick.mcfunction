# Macro: draws random integer 1..$(max) into #pick rms_rng
$execute store result score #pick rms_rng run random value 1..$(max)
