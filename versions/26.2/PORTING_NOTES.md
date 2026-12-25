# Killstreak — Minecraft 26.2 (Fabric, Unobfuscated / Java 25)

- **Gradle**: `9.5.1`
- **Fabric Loom**: `1.17-SNAPSHOT` (`net.fabricmc.fabric-loom`, no Yarn)
- **Fabric Loader**: `0.19.3`
- **Fabric API**: `0.161.0+26.2`
- **Mod Menu**: `20.0.3`
- **Key Mojang API renames vs 1.21.11**:
  - `MinecraftClient` → `Minecraft` (`Minecraft.getInstance().gui.setScreen(...)`)
  - `DrawContext` → `GuiGraphics`
  - `Text` → `Component`
  - `TranslatableTextContent` → `TranslatableContents`
  - `Identifier.of(ns, path)` → `Identifier.fromNamespaceAndPath(ns, path)`
