# Legacy NeoForge item/fluid handler API (relocated)

NeoForge 26.3 deleted the old `IItemHandler` / `IFluidHandler` API (deprecated in 26.2 in favour of the
transfer API, `ResourceHandler<ItemResource>` / `ResourceHandler<FluidResource>`). Create still uses the old
API internally everywhere, so the 26.2 classes (and their adapters to the transfer API) are copied here from
NeoForge's `26.2.x` branch and **relocated** from `net.neoforged.neoforge.*` to `com.simibubi.create.legacy.neoforge.*`
so they never clash with NeoForge's own module packages.

These files keep their original license: **LGPL-2.1-only** (Copyright (c) Forge Development LLC and contributors /
NeoForged). Capabilities themselves already use the transfer API in 26.2/26.3; the adapters here bridge Create's
internal handlers to it (`IItemHandler.of(...)`, `ItemResourceHandlerAdapter`, `FluidResourceHandlerAdapter`).
Long-term: port Create's internals to the transfer API and delete this folder.
