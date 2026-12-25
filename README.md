# Killstreak — Multi-Version (Fabric) by leverfall_

## Готовые к автосборке в GitHub Actions
- **`versions/1.20.1`** — Minecraft `1.20.1–1.20.4` (Java 17, Gradle `8.10.2`, Fabric API `0.92.2+1.20.1`, Mod Menu `7.1.0`)
- **`versions/1.21.4`** — Minecraft `1.21.4` (Java 21, Gradle `8.12.1`, Fabric API `0.119.2+1.21.4`, Mod Menu `13.0.3`)
- **`versions/1.21.5`** — Minecraft `1.21.5` (Java 21, Gradle `8.12.1`, Fabric API `0.128.2+1.21.5`, Mod Menu `14.0.0`)
- **`versions/1.21.11`** — Minecraft `1.21.11` (Java 21, Gradle `8.14.2`, Fabric API `0.141.2+1.21.11`, Mod Menu `17.0.0`)

## Заготовки под деобфусцированный Minecraft 26.x (Java 25, без Yarn)
- **`versions/26.1.2`** — Fabric API `0.155.3+26.1.2`, Mod Menu `18.0.2`, Loom `1.17-SNAPSHOT`, Gradle `9.5.1`
- **`versions/26.2`** — Fabric API `0.161.0+26.2`, Mod Menu `20.0.3`, Loom `1.17-SNAPSHOT`, Gradle `9.5.1`
- **`versions/26.3`** — Fabric API `0.161.0+26.3`, Mod Menu `21.0.0-beta.1`, Loom `1.18.2`, Gradle `9.7.1`
- **`versions/26.4`** — Fabric API `0.169.2+26.4`, Mod Menu `22.0.0-alpha.3`, Loom `1.19-SNAPSHOT`, Gradle `9.8.0`

## Распознавание убийств на всех языках
- Прямой перехват `TranslatableTextContent` (`death.attack.*`, `death.fell.*`) — работает на всех 130+ языках Minecraft.
- Резервные регулярки без `^` и с очисткой `§`-кодов для 19 языков (RU, UK, EN, DE, FR, ES, PT, PL, IT, TR, NL, CS, SV, ID/MS, VI, ZH, JA, KO, AR).
