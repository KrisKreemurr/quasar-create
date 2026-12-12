# Quasar MC changes to Create: Adapted

Fork of [AlexSensey/create-adapted](https://github.com/AlexSensey/create-adapted) (MIT) for the Quasar MC pack
(Minecraft 26.3, NeoForge 26.3, **Vulkan only**). Upstream only has 26.2 source, so this branch ports it.

## Rules
- **No OpenGL anywhere.** The pack renders through Vulkan only.
- Our changes are marked `Quasar MC` in comments so upstream fixes stay easy to pull.

## Port to 26.3 (branch `port-26.3`)
- Build: MC 26.3, NeoForge 26.3.0.115; Windows-only Java paths removed; CI with an API probe
  (`.quasar/probe.txt`, `tools/probe.sh`) and full API dump (`tools/dump-api.sh` → branch `api-26.3`).
- Registrate jar: `ResourceLocation` → `Identifier` remap now applied at compile time too.
- **Flywheel: OpenGL backend removed.** `Flywheel/common/src/backend` and `neoforge/src/backend` are not
  compiled; a few config enums live in `Flywheel/quasar-nogl`. `off` is the only backend (Create draws through
  the vanilla path). Debug info/commands no longer touch GL.
- **Catnip:** stencil clipping without GL (draws unclipped for now); config types resolved by name at runtime
  (FML 12 renamed COMMON→LOCAL, SERVER→SYNCED); 26.3 render API (renderpearl pipelines, explicit render passes).
- **Legacy item/fluid handlers:** NeoForge 26.3 deleted `IItemHandler`/`IFluidHandler` & co. The 26.2 classes are
  copied (LGPL-2.1, see `src/main/java/com/simibubi/create/legacy/neoforge/README.md`) and relocated to
  `com.simibubi.create.legacy.neoforge`.
- Mechanical 26.3 renames: block codecs removed, `PushReaction` values, `PoseStack.rotate`, `syncVelocity`,
  `placeItemBackInInventory/drop(…, Prediction)`, `swing(hand, SwingAnimation, bool)`, sign text slots,
  `canBeConnectedTo` (redstone), `placeBlock` (block item BE tags), item layer `setQuads`, `MaterialInfo`
  shade direction, `shouldRender(…, partialTick)`, `ServerLevel/ServerPlayer` in `playerDestroy`, GLFW → `InputConstants`.
- Helpers for removed vanilla APIs: `QuasarFuel` (COOKING_FUEL component), `QuasarStripping` (axe strip / scrape /
  wax-off without `AxeItem`/`ItemAbilities.AXE_*`).
- Trains: carriage uses `isLocalClientAuthoritative()` (fixes the forward/back shudder) and
  `createInterpolationHandler()` → `InterpolationHandler.NO_OP`.
- Missing-jar message points at `.minecraft/create_original`.

## Left out / disabled for now (TODO)
- **Worldgen** (zinc ore, striated ores): 26.3 replaced the feature system. The pack places zinc itself.
- **Datagen** (recipe/registry providers): only used at build time; generated JSON is shipped as-is.
- **Potion mixing** in the mixer: brewing is data-driven in 26.3 (`BrewingRecipe`); needs a rewrite.
- **Curios compat**, **cardboard armor trim textures** (trims are palette-based in 26.3).
- First-person extendo grip / zapper item drawing rebuilt on `ItemModelResolver` (check it looks right).

## Runtime linkage pass (26.3)
- Furnace fuel: Registrate's `burnTime()` writes NeoForge's `furnace_fuels` data map, which 26.3 removed
  (crash: `NoSuchFieldError NeoForgeDataMaps.FURNACE_FUELS`). Items now get the vanilla `COOKING_FUEL`
  component through `QuasarFuel.fuel(ticks)` instead.
- The ResourceLocation -> Identifier jar remap now also drops the shim's identity conversions
  (`fromIdentifier` / `asIdentifier`), which otherwise became calls to methods that do not exist.
- CI's `tools/refs.sh` lists every Minecraft/NeoForge field and method our jar and its bundled libraries
  touch, tagged with the calling class, so missing members can be found before the game hits them.
- Data: 26.3 renamed loot JSON keys (`condition`/`function` -> `type`, `conditions` -> `condition`,
  `functions` -> `modifier`, `block_state_property` -> `match_block`). Fixed the `potato_recovery`
  enchantment (its bad `requirements` stopped every world from loading) and converted all 640 generated
  loot tables with `tools/convert_loot_26_3.py`. Silk-touch checks now use `minecraft:tool/can_silk_touch`.
- Data: recipe-unlock advancements use `"recipes"` (26.3) instead of `"recipe"` (1048 files).
- CI: `tools/atcheck.sh` checks every mixin injection point against the real 26.3 bytecode.

## Port to 26.4 (branch `quasar/26.4`)
- Build: MC 26.4, NeoForge 26.4.0.21-beta. CI artifact `quasar-create-26.4`; API dumps go to branch `api-26.4`.
- **Fluids:** 26.4 has one `Fluid` per liquid (source/level states) and no `FluidType`. Registrate's fluid builder
  is no longer used. `AllFluids` registers with `DeferredRegister`; there are new `CreateFlowingFluid` and
  `CreateFluidEntry` classes, and `RemapHelper` keeps the old `flowing_*` ids loading.
  The `flowing_*` entries are gone from the fluid tags.
  Losses: no lighter-than-air fluids, and no custom honey/chocolate fog.
- **Sounds:** block sounds are data-driven `block_sound_set`s (`data/create/block_sound_set`, `BlockSounds`).
- **Dispensers:** data-driven dispense-behaviour lists (`DispenserBehaviorConverter`). The minecart contraption
  has no dispenser behaviour for now.
- **Client registries:** BE renderers, entity renderers, menu screens, particles and the train map decoration
  are registered through `RegisterEvent` (`CreateClient`). `AllMenuTypes` uses `DeferredRegister`, and menus open
  through `MenuOpening`.
- **Registrate (bytecode patch in build.gradle):**
  - `DeferredHolder.getKey()` → `key()`.
  - The one-argument `DeferredHolder` constructor → `(key.registryKey(), key)`.
  - The `DeferredHolder` class patched into the dev classpath doesn't exist in production NeoForge, so a dev run
    alone doesn't prove Registrate links. Boot the jar on a real server.
- **Commands:** 26.4 only accepts `Commands.hasPermission(...)` requirements. Create's commands had been opened up
  to everyone (`cs -> true`) in earlier ports. They are back at upstream levels: gamemaster (2) for anything that
  changes the world (`/create train|glue|coupling|passenger|dumpRailways`, clone, killtps…), and everyone for
  client/info ones (`/createoverlay`…).
- **Catnip/Ponder:** GUI pipelines are derived from `RenderPipelines.gui(...)` and return `GuiPipeline`.
  Ghost blocks use the block pipeline with depth writes off.
- **Flywheel:** backend/light-smoothness/debug-mode commands removed (their arguments no longer exist).
- Removed: `EntityRenderersThreadSafetyMixin` (its target is gone), the toolbox hover-slot override, and the
  cardboard flammability override (flammability is data-driven now).
- Checked: compiles, mixin targets resolve, bytecode link check is clean, and the dedicated server boots.
  Not yet tested in game (needs a GPU client).
