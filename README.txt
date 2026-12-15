LebenFabric - Fabric-Mod fuer Minecraft 26.3
- 3 Leben pro Spieler
- Schlaegt dich ein Spieler, bist du 20 Sekunden im Combat (der Angreifer auch)
- Stirbst du im Combat -> 1 Leben weg. Ausserhalb Combat -> nichts
- Bei 0 Leben: Kick, du kommst nicht mehr rein (Leben stehen in config/leben.json)
- /leben zeigt deine Leben
- Einstellungen (Leben, Combat-Zeit) oben in LebenMod.java

Bauen: Java 25 + Gradle 9.6.0
  gradle wrapper --gradle-version 9.6.0
  ./gradlew build
Fertige Mod: build/libs/leben-fabric-1.0.jar -> in den mods-Ordner
Fabric API (0.161.0+26.3 oder neuer) muss ebenfalls im mods-Ordner liegen.
Wenn etwas nicht baut: die Dateien in src/ in die offizielle Fabric-Beispiel-Mod kopieren.

--- Einfachster Weg: GitHub baut alles (helden.zip) ---
1. Kostenloses Konto auf github.com, oben rechts "+" -> "New repository", Namen eingeben, "Create repository".
2. "uploading an existing file" anklicken, ALLEN Inhalt des Ordners LebenFabric (inkl. Ordner .github) hineinziehen, "Commit changes".
3. Oben auf "Actions" -> den Lauf abwarten (ca. 3-5 Minuten, gruener Haken).
4. Lauf anklicken -> unten bei "Artifacts" auf "helden" klicken = Download von helden.zip. Das Zip beim Hoster hochladen.
