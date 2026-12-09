# Reticmod (Minecraft 1.20.1, Forge 47.x)

Reticulated python add-on for **Snekcraft 1.2.2**. It extends Snekcraft's `SnakeBase`, so
retics get Snekcraft's resting/curling, breeding + egg laying, snake bag, shoulder riding and shedding.
This is an add-on, not a fork: it contains none of Snekcraft's code or art, and Snekcraft must be installed.

## What it adds
- Reticulated python (40 HP, long segmented body, slithers/coils, tongue flick)
- 11 morphs: Normal, Tiger, Albino, Golden Child, Super Tiger, Platinum, Anthrax, Sunfire, Motley, Lavender Albino, Jaguar
- 3 patterns: normal, Pied, and Kalatoa (dark body with ringed diamonds and pale spots)
- Genetics: offspring mix both parents, ~5% random mutation. Special pairs (about 30%): tiger x tiger = Super Tiger,
  golden child x tiger = Sunfire, albino x platinum = Lavender Albino, tiger x anthrax = Jaguar, normal x motley = Motley.
  Pattern is inherited the same way, so Kalatoa x Kalatoa stays Kalatoa
- Own egg block (hatches into retics with the parents' genetics) and a spawn egg
- Adults hunt chickens, rabbits and pigs; their bite slows the target (constricting)
- Natural spawns in jungles, swamps and mangrove swamps (about 1 in 3 is a non-normal morph, ~4% are Kalatoa)
- Feed raw chicken / rabbit / porkchop to heal and breed

## Build
1. Install JDK 17 and Gradle 8.1.1 (or run `gradle wrapper --gradle-version 8.1.1` once, then use `./gradlew`).
2. Copy `snekcraft-1_2_2.jar` into `libs/` (keep that exact filename).
3. `gradle build`
4. Jar: `build/libs/reticmod-1.20.1-1.0.0.jar`. Put it in your instance's `mods` folder next to Snekcraft.

`gradle runClient` launches a dev client with both mods.

## GitHub
Push the folder to a repo; the included workflow builds the jar on every push (Actions tab > build > artifact).
It needs a repository secret `SNEKCRAFT_JAR_URL` = the direct download link of the Snekcraft file from its Modrinth page,
so the Snekcraft jar never has to be committed.

## Notes
- Do not commit the Snekcraft jar to a public repo (it is All Rights Reserved). `.gitignore` already excludes `libs/*.jar`.
- Textures are generated placeholders drawn to match the model's UV layout; swap the PNGs in
  `assets/reticmod/textures/entity/reticulated_python/` (64x64) any time.
