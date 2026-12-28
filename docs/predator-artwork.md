# Alien predator sprite

Scorpio retains its saved class identity and combat behaviour. Its player-facing name is **alien predator**, and `ScorpioSprite` uses `predator.png`. The acidic variant continues to use the unchanged `scorpio.png` sheet.

Run `java scripts/PreparePredatorSprites.java` from the repository root to rebuild the packaged sheet from [the generated artwork](../art/predator.png). The script removes the idle alert marks and aligns the poses by their foot positions. It scales directly to the texture resolution so the amber visor, silver mask and bronze armour retain their detail.

The 288×204 sheet contains four columns and three rows of 72×68 texture pixels each. Each pose occupies 18×17 logical pixels in the game. Frames 0–2 are idle, 3–4 attack, 5–6 movement and 7–10 death. The final cell is empty.
