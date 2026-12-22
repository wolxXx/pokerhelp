# pokerhelp
app for helping while playing poker. like referree :) 

## Aufbau

- `shared`: Pokerlogik, Spielablauf und Oberfläche für alle Plattformen
- `app`: Android-App
- `desktop`: Desktop-App für macOS, Windows und Linux

## Bauen

```
./gradlew :app:assembleDebug     # Android
./gradlew :desktop:run           # Desktop direkt starten
./gradlew :desktop:packageDeb    # Installer für Linux (nur unter Linux)
./gradlew :desktop:packageMsi    # Installer für Windows (nur unter Windows)
./gradlew :desktop:packageDmg    # Installer für macOS (nur unter macOS)
./gradlew :shared:jvmTest :desktop:test
```

## Neue Version veröffentlichen

```
git tag v1.1.0
git push origin v1.1.0
```

GitHub Actions baut daraus alle Installer und legt unter „Releases" einen Entwurf an.
Erst mit „Publish release" wird er öffentlich. Tags müssen wie `v1.2.3` aussehen.

## Erster Start

Die Desktop-Installer sind nicht mit einem gekauften Zertifikat signiert, deshalb warnt das System:

- **macOS:** App einmal öffnen und die Meldung schließen, dann unter
  „Systemeinstellungen → Datenschutz & Sicherheit" auf „Dennoch öffnen" klicken.
- **Windows:** „Weitere Informationen" und dann „Trotzdem ausführen" wählen.
