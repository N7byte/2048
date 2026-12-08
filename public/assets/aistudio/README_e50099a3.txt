2048 NUMBER PUZZLE - ORIGINAL SOUND PACK
All audio files are original synthesized sounds. No Pokémon sounds or copyrighted game audio.

Use:
01_tile_slide.wav: whenever a tile moves.
02_tile_merge.wav: generic merge sound if not using tier-specific sounds.
03_merge_4.wav through 10_merge_512.wav: optional distinct merge tones based on resulting tile value.
11_merge_1024.wav: milestone merge sound.
12_2048_victory.wav: when the player creates 2048.
13_new_game.wav: when a new game starts.
14_button_click.wav: UI button tap.
15_undo.wav: undo action.
16_game_over.wav: no more valid moves.
17_calm_background_loop.wav: loop continuously as low-volume background music.

Put files in public/audio/. On mobile browsers, initialize/resume audio after the first user gesture.
Add master mute, separate music/effects volume, persist preferences, preload short effects,
avoid overlapping repeated effects, and gracefully handle missing files.
