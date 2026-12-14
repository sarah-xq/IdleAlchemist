# AI-influenced Decision Records (ADR)

## App Icon Creation

- **Decision:** Design a low-poly wizard hat with a glowing cyan crystal staff leaning against it on a deep abyssal purple background, then convert it into scalable Android Adaptive Icon XML layers.

- **Context:** Required a cohesive app launcher icon that matches the dark purple theme of the game and can adapt cleanly across different Android device icon masks without clipping.

- **Options Considered:** Generating a low-poly 3D-styled render versus a retro pixel-art version, and shipping flat raster PNGs versus layered Android vector XML drawables.

- **AI Contribution:** Generated both low-poly and pixel-art visual concepts, then translated the chosen low-poly design into separate `ic_launcher_background.xml`, `ic_launcher_foreground.xml`, and `ic_launcher.xml` adaptive vector files.

- **Consequences / Tradeoffs:** Vector XML layers ensure sharp scaling at any screen resolution and safe-zone compliance on Android, at the cost of simplifying smooth 3D gradients into discrete faceted polygons.

- **Rationale**: I went for the low-poly look instead of the pixelated one, since it fit with the games aesthetic more closely and looked better on smaller screens.

## Loading Screen Creation

- **Decision:** Create a self-contained HTML5 Canvas loading animation where the staff lifts to gently tap the left side of the wizard hat twice before both vanish into a volumetric blue smoke cloud and rematerialize.

- **Context:** Wanted an engaging, on-brand splash/loading screen that brings the static app icon to life while cycling through alchemical status messages and a progress bar.

- **Options Considered:** CSS-animated SVG shapes with blocky pixel smoke versus a custom high-DPI HTML5 Canvas 2D renderer with angled tip-to-hat contact and soft volumetric radial-gradient smoke.

- **AI Contribution:** Iteratively coded and refined the Canvas 2D drawing routines, animation easing curves, staff-to-hat contact geometry, and layered blue smoke particle system, while also debugging syntax issues.

- **Consequences / Tradeoffs:** Achieves smooth 60fps performance and rich shading with zero external library dependencies, though fine-tuning procedural canvas geometry and particle physics is more complex than standard CSS animations.

- **Rationale**: I ended up not implementing the loading screen, since it was way too complex and didn't really match the idea I had in my head. Despite lots of iteration, I didn't feel satisfied with the outcome.
