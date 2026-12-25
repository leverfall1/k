# Killstreak — Minecraft 26.1.2 (Fabric, Unobfuscated / Java 25)

- **Gradle**: `9.5.1`
- **Fabric Loom**: `1.17-SNAPSHOT` (`net.fabricmc.fabric-loom`, no Yarn)
- **Fabric Loader**: `0.18.4`
- **Fabric API**: `0.155.3+26.1.2`
- **Mod Menu**: `18.0.2`
- **Key Mojang API renames vs 1.21.11**:
  - `MinecraftClient` → `Minecraft` (`Minecraft.getInstance().setScreen(...)`)
  - `DrawContext` → `GuiGraphics`
  - `Text` → `Component`
  - `TranslatableTextContent` → `TranslatableContents`
  - `Identifier.of(ns, path)` → `Identifier.fromNamespaceAndPath(ns, path)`
