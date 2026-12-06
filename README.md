# Chef's Delight & Ocean's Delight Compat

Chef's Delight's Chef and Cook villagers also trade Ocean's Delight's ingredients and
dishes: each profession gets one extra offer per level, so the Chef sells braised sea
pickle, squid rings, guardian soup and cabbage-wrapped elder guardian, and the Cook buys
guardian meat, tentacles and fugu slices.

Requires Farmer's Delight, Chef's Delight and Ocean's Delight on Minecraft 1.21.1 / NeoForge.
Bugs and questions: comment on the [CurseForge page](https://www.curseforge.com/minecraft/mc-mods/chefs-delight-oceans-delight-compat),
or DM [@kuronami333 on X](https://x.com/kuronami333).

## What it does

- Chef (level 1 to 4) sells one Ocean's Delight dish per level for 1 to 4 emeralds;
  at level 5 it buys elder guardian slices for emeralds.
- Cook buys the raw catch at levels 1 to 3 (guardian, tentacles, fugu slices) and sells
  honey fried kelp and fugu rolls at levels 4 and 5.
- Prices, max uses, experience and price multiplier follow Chef's Delight's own bands.
  Nothing is added when a villager rolls its two offers, so the host's trades stay in play.

## Build

```bash
_tools/gw . build      # from the repo root of minecraft-mod-dev: _tools/gw mod-177-chefsdelight-oceansdelight-compat build
```

Output: `build/libs/chefsdelight_oceansdelight_compat-0.1.0.jar`.

## License

[All Rights Reserved](LICENSE) — modpack inclusion welcome, no credit required.
Farmer's Delight is made by vectorwing; Chef's Delight by Redstone Games; Ocean's Delight by Scouter456.
