# Killstreak — Minecraft 26.4 (Fabric, Unobfuscated / Java 25)

- **Gradle**: `9.8.0`
- **Fabric Loom**: `1.19-SNAPSHOT` (`net.fabricmc.fabric-loom`, no Yarn)
- **Fabric Loader**: `0.20.1`
- **Fabric API**: `0.169.2+26.4`
- **Mod Menu**: `22.0.0-alpha.3`
- **Key Mojang API renames vs 1.21.11**:
  - `MinecraftClient` → `Minecraft` (`Minecraft.getInstance().gui.setScreen(...)`)
  - `DrawContext` → `GuiGraphics`
  - `Text` → `Component`
  - `TranslatableTextContent` → `TranslatableContents`
  - `Identifier.of(ns, path)` → `Identifier.fromNamespaceAndPath(ns, path)`
