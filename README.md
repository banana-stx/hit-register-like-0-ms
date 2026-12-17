# HitFlow (Fabric, Minecraft 1.21.11)

Client-side hit latency polish. One click = one attack. No automation.

- instantAttack: the click sends the attack right away instead of waiting for the next client tick (saves up to 50 ms, ~25 ms on average).
- predictedHurtFlash: target's red hurt-flash shows instantly. Cosmetic only; the server still decides the real hit and knockback.
- removeMissLockout (off by default): removes vanilla's 0.5 s click lockout after swinging at air in survival.

- HUD panel (showHud): centred above the hotbar, between hearts and hunger:  HIT 62 ms | AVG 58 | PING 41 | SENT 12/12
  - HIT  = time from your attack packet leaving to the server's damage reply for that target
  - AVG  = average of your last 10 confirmed hits
  - PING = your latency from the tab list
  - SENT = attack packets sent / clicks aimed at an entity. Red means a click never produced a packet.
  - Hides itself after 8 s without a hit (hudHideAfterSeconds, 0 = always). hudYOffset moves it up/down.

Config: config/hitflow.json (created on first launch).

## Build
1. Versions are already set in gradle.properties (Fabric API 0.141.7+1.21.11, loader 0.20.1, Loom 1.20).
2. Run:  gradle build   (needs Gradle 9+ and Java 21; or download the Fabric example mod and copy its gradlew files in)
3. The jar is in build/libs/hitflow-1.0.0.jar (not the -sources one). Put it in your mods folder with Fabric API.

Not compiled/tested by the author in the sandbox (no access to Fabric Maven). If a mixin fails to apply, the game log names the exact method.

## No Java/Gradle on your PC? Build on GitHub for free
1. Create a new empty GitHub repository.
2. Upload ALL files from this folder (including the hidden .github folder) to it.
3. Open the Actions tab, wait for "build-jar" to turn green (2-4 min).
4. Open that run, download the "hitflow-jar" artifact, unzip it: hitflow-1.0.0.jar is inside.
