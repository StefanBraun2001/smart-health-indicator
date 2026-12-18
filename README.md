# Smart Health Indicator

Client-side Fabric mod. Shows entity health as floating text above/below
nearby entities and as a line under your crosshair - built as a
maintained, non-freezing replacement after older health-indicator mods on
Modrinth either stopped getting updated or started showing stale/wrong
health on multiplayer servers.

Current build: **0.1.7** (alpha), **MC 26.4 only**.
Older MC 26.3 and 26.2 builds stay published on the
[Releases](../../releases) page for anyone still on that version, but are no
longer developed. Build from source with `./gradlew build` inside `26.4/`. See
[docs/GUIDE.md](docs/GUIDE.md) for a full walkthrough of every setting.

**GitHub-only, not on Modrinth.** A subsequent, silent change to
Modrinth's rules disqualifies this mod from that platform, so GitHub
Releases is the only distribution channel going forward.

## Install

Needs Fabric Loader + **Fabric API**. Optionally install **Cloth Config API** (for the in-game settings screen) and **Mod Menu**. Without Cloth Config the mod runs normally; change settings with the
standalone [config editor](tools/config-editor.html) (one HTML file, works in
any browser on any OS - open it, load `config/smarthealthindicator.json`, edit,
save) or edit the JSON by hand.

## Features

- **Three presets**, each its own "filter + range" profile with a dedicated
  toggle key (default **G** for Preset 1, **B** for Preset 2, **Up arrow** for Preset 3) - only one
  can be active at a time. Pressing a preset's own key while it's active
  turns the whole world overlay off; pressing the other preset's key
  switches straight over. Shows an "ON"/"OFF"/"Preset N" message above the
  hotbar when pressed, same feedback style as Smart Auto Mine/Attack. The
  active preset is saved and persists across restarts. Defaults: Preset 1 =
  damaged-only within 8 blocks, Preset 2 = every entity within 12 blocks, Preset 3 = every entity within 24 blocks -
  both the mode and the horizontal/vertical radius (blocks, float, checked
  independently) are fully configurable per preset. The hold-to-peek key,
  its own behavior setting, and the crosshair line are all unaffected by
  which preset (if any) is active.
- **World overlay**: floating health above an entity's head and/or at its
  feet - either or both, independently toggleable. Shown as text
  ("12.3 / 20.0", full float precision, configurable decimal places) or,
  optionally, as a row of vanilla heart icons instead.
  - **Prioritize head over feet**: with both anchors on, shows only the
    head text when it has a clear line of sight, falling back to feet only
    when the head position itself is blocked (e.g. a 2-block-high space) -
    avoids showing the same entity's health twice when nothing blocks
    either anchor.
  - Optional entity-name line drawn above the health text (one toggle,
    applies to both anchor points).
  - **Hearts display**: swaps the text for vanilla's own heart sprites
    (same textures/sizing as your own health bar). Since hearts can't show
    fractional health, a small checkmark is stamped on the last heart when
    a mob is genuinely at full health (as opposed to rounding up to look
    full, e.g. 19.7/20.0).
  - **Combined jockey indicator**: a jockey (a living entity riding
    another living entity - boats/minecarts don't count) can show one
    indicator for the whole stack instead of one per member, cycling
    through each member's health every 2 seconds with a distinct color per
    stack position (bottom = blue-ish). An optional prefix marks which
    member is currently shown: `B`/`T` for a 2-member stack, or
    `B`/`M1`/`M2`/.../`T` for 3 or more.
  - Real occlusion: opaque blocks (stone, dirt, doors, ...) always hide it
    for every entity, no exceptions. Non-occluding blocks (leaves, ...) can
    optionally still show through, but only for whatever entity is currently
    under your crosshair - a targeted peek, not a radius-wide x-ray. Glass
    and panes don't hide it unless **Hide mobs behind glass** is turned on
    (default: off).
- **Hold-to-peek key** (default **H**): while held, temporarily shows
  every entity in range regardless of the active preset. Configurable
  behavior: force "show all", force "damaged only", or just respect the
  active preset's mode (falling back to "show all" only if no preset is
  active). Works even with no preset active.
- **Crosshair line**: name and health (float precision, or hearts) of
  whatever living entity you're currently aiming at, shown as two lines
  near the crosshair, gated by your actual interaction reach.
- **Entity filtering**: hostile/passive/players/self category toggles
  (using vanilla's own mob-category classification, not a hardcoded mob
  list), plus per-entity-type and per-player-name lists that can be used
  as either a blacklist or a whitelist. Invisible mobs and players are
  hidden by default. Applies to both the world overlay and the crosshair
  line.
- **Text scale** option to shrink (or grow) all of the above.
- **F1**: hides the indicators with the rest of the HUD, unless **Show when
  HUD is hidden** is turned on (default: off).
- **Optional health-text caching**: off by default (recomputing every
  frame is already cheap). When enabled, reuses formatted text for a
  configurable duration (0-1000ms) - expires by wall-clock time, not game
  ticks, and is cleared on disconnect/rejoin, so a stalled or laggy server
  connection can never leave stale numbers stuck on screen. Entity
  presence/range is always checked live regardless of this setting.
- Cloth Config screen + Mod Menu entry, split into tabs (General, Presets,
  Overlay, Jockeys, Filtering) with settings that only matter in a specific
  configuration (e.g. the full-health checkmark, the cache duration) hidden
  until the setting they depend on is actually turned on.

## Building from source

```
cd 26.4
./gradlew build
```

Built jar lands in `26.4/build/libs/`. Needs JDK 25.

## AI disclosure

This mod's code was generated by Claude (Sonnet 5), based on feature
requests and iterative feedback from the repository owner, including a
Health Indicators (Modrinth) source read to match specific behaviors on
request.

## License

MIT - see [LICENSE](LICENSE).
