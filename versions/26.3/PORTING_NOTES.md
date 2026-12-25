# Killstreak — Minecraft 26.3 (Fabric, Unobfuscated / Java 25)

- **Gradle**: `9.7.1`
- **Fabric Loom**: `1.18.2` (`net.fabricmc.fabric-loom`, no Yarn)
- **Fabric Loader**: `0.19.3`
- **Fabric API**: `0.161.0+26.3`
- **Mod Menu**: `21.0.0-beta.1`
- **Key Mojang API renames vs 1.21.11**:
  - `MinecraftClient` → `Minecraft` (`Minecraft.getInstance().gui.setScreen(...)`)
  - `DrawContext` → `GuiGraphics`
  - `Text` → `Component`
  - `TranslatableTextContent` → `TranslatableContents`
  - `Identifier.of(ns, path)` → `Identifier.fromNamespaceAndPath(ns, path)`
