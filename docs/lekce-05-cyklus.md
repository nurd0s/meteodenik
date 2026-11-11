
# Lekce 05 – Tabulka životního cyklu

Testovací zařízení: Pixel 8, Android 17, API 37.2
Aplikace: MeteoDenik
Logcat filtr: tag:Cyklus

| Scénář | Můj předpoklad           | Skutečnost z Logcatu | Proč se to liší / vysvětlení |
|---|--------------------------|---|---|
| 1. Start aplikace | onCreate → onStart       | onCreate → onStart → onResume | Android vytvoří aktivitu, zobrazí ji a umožní interakci. |
| 2. Rotace displeje | onPause → onStop → onDestroy | onPause → onStop → onDestroy (isFinishing=false) → onCreate (savedInstanceState není null) → onStart → onResume | Změna konfigurace způsobila zničení a opětovné vytvoření aktivity. Aktivita se neukončovala trvale. |
| 3. Stisk Home | onPause → onStop → onDestroy | onPause → onStop | Aktivita přešla na pozadí, ale nebyla zničena. |
| 4. Návrat do aplikace | onStart → onResume   | onStart → onResume | Původní instance aktivity stále existovala, proto nebylo potřeba nové onCreate. |
| 5. Stisk Zpět | onPause → onStop → onDestroy   | onPause → onStop → onDestroy (isFinishing=true) | V mém testu stisk Zpět aktivitu ukončil. Hodnota isFinishing=true potvrzuje ukončování aktivity. |
| 6. am kill na pozadí a návrat | onPause → onStop → onDestroy   | PROCESS ENDED → PROCESS STARTED → onCreate (savedInstanceState není null) → onStart → onResume | Proces byl ukončen bez volání onDestroy. Při návratu Android spustil nový proces a vytvořil aktivitu s uloženým stavem. |

## Závěr

Při testování jsem zjistil, že stisk Home a rotace
displeje mají odlišné důsledky.

Při stisku Home zůstala aktivita v paměti a po
návratu pokračovala voláním onStart a onResume.

Při rotaci byla původní aktivita zničena a vytvořena
nová. Hodnota isFinishing=false potvrdila, že nešlo
o trvalé ukončení.

Při stisku Zpět jsem na svém emulátoru naměřil
isFinishing=true.

Příkaz am kill ukončil proces na pozadí bez
volání onDestroy. To ukazuje, že se na onDestroy
nelze spoléhat při ukládání důležitých dat.
