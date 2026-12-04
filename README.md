# Butcher Hero – Floating Fight Calculator

Progetto Android nativo minimale per una bolla flottante sopra il gioco.

## Funzioni
- Bolla rossa trascinabile.
- Pannello compatto sovrapposto alle altre app.
- Calcolo offline.
- Kill garantita senza critici né evasione.
- Stima probabilistica tramite 20.000 simulazioni con crit chance ed evasione.
- Regen ogni 5 secondi, attiva durante lo scontro e limitata agli HP massimi.

## Requisiti per compilare
- Android Studio recente
- JDK 17
- Android SDK Platform 35

## Come generare l'APK
1. Estrai lo ZIP.
2. Apri Android Studio → Open → seleziona la cartella `ButcherFloatingCalculator`.
3. Attendi il Gradle Sync.
4. Se richiesto, installa Android SDK 35 e usa JDK 17.
5. Seleziona Build → Build Bundle(s) / APK(s) → Build APK(s).
6. Trovi l'APK in `app/build/outputs/apk/debug/app-debug.apk`.

## Installazione su Xiaomi / Redmi
1. Trasferisci `app-debug.apk` sul telefono e installalo. Se Android lo chiede, autorizza l'installazione da quella sorgente.
2. Apri **Butcher Fight Bubble**.
3. Premi **Concedi permesso overlay** e abilita "Consenti visualizzazione sopra altre app".
4. Torna all'app e premi **Avvia bolla flottante**.
5. Apri Butcher Hero: la bolla rossa `BH` resta sopra il gioco. Tocca per aprire il calcolatore, trascina per spostarla.
6. Se MIUI/HyperOS interrompe il servizio: Impostazioni → App → Gestisci app → Butcher Fight Bubble → Batteria → Nessuna restrizione. Se disponibile, abilita anche Avvio automatico.

## Modello di combattimento adottato
- Il giocatore colpisce per primo.
- Se il colpo non è letale, trascorrono 5 secondi: si applica la regen (senza superare gli HP massimi), poi il nemico contrattacca.
- Il colpo letale chiude lo scontro prima del contrattacco.
- Nessun critico/evasione nella kill garantita.
- La percentuale con crit/evasione è una stima Monte Carlo su 20.000 combattimenti, non una garanzia.

## Nota
Questa è una prima build sorgente: l'APK deve essere compilato con Android Studio. Non è stato compilato o testato su un dispositivo fisico in questa sessione.


## Compilazione direttamente online (senza Android Studio)
Il progetto include una GitHub Actions workflow in `.github/workflows/android.yml`.

1. Crea un repository GitHub (può essere privato) e carica il contenuto di questo progetto.
2. Apri la scheda **Actions** del repository.
3. Se richiesto, abilita GitHub Actions.
4. Seleziona **Build Android APK** e premi **Run workflow**.
5. Attendi il completamento del job.
6. Apri il job completato, vai in **Artifacts** e scarica `Butcher-Fight-Bubble-debug`.
7. Estrai lo ZIP dell'artifact: contiene `app-debug.apk`.

La compilazione online non richiede Android Studio sul tuo PC. GitHub richiede un account e l'accesso al repository. L'APK debug è adatto a installazione personale; non è una release firmata per il Play Store.
