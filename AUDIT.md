# AUDIT.md: bezpečnostní audit MeteoDeníku

Stav k 18. 12. 2026, projekt `cz.utb.meteodenik`.

| # | Bod | Nález | Závažnost | Oprava | Stav |
|---|-----|-------|-----------|--------|------|
| 1 | Tajemství v kódu | V kódu není žádný klíč, Open-Meteo klíč nevyžaduje (`data/Sit.kt` obsahuje jen veřejnou URL). Cvičný klíč jsem v 13.2 dal do `local.properties` a čtu ho přes `BuildConfig`. | Nízká | Klíč mimo zdrojáky (13.2) | Opraveno |
| 2 | Tajemství v historii Gitu | `git log --all -G"(api[_-]?key|secret|password)"` a `git log -- local.properties` nic nenašly. `.gitignore` ignoruje `local.properties`, `*.jks`, `*.keystore`. | N/A | – | Ověřeno, bez nálezu |
| 3 | Exportovaná komponenta bez ochrany | Vlastní `exported="true"` má jen `MainActivity` (launcher, musí být). Z knihoven mají `exported="true"` `SystemJobService` (WorkManager, chráněná oprávněním `BIND_JOB_SERVICE`) a `DiagnosticsReceiver` (chráněný oprávněním `DUMP`), volat je může jen systém. `ComponentActivity` a `PreviewActivity` pocházejí z knihoven `debugImplementation` a v release merged manifestu nejsou (ověřeno hledáním v `merged_manifests/release`). Vlastní providery mají `exported="false"`, z adb shellu přístup selhal na `SecurityException`. | Nízká | – | Akceptované riziko (launcher) |
| 4 | Intent redirection | Aplikace nespouští žádný Intent sestavený z přijatých extras. Jediný Intent v `PolohaKarta.kt` otevírá nastavení vlastní aplikace. | N/A | – | Bez nálezu |
| 5 | WebView s JavaScriptem | Aplikace nepoužívá WebView. | N/A | – | Bez nálezu |
| 6 | `addJavascriptInterface` | Bez WebView neexistuje. | N/A | – | Bez nálezu |
| 7 | SQL injekce | Přístup k datům jde přes Room DAO s parametry. `MestaProvider` ignoruje `selection` a `selectionArgs` a nikde neskládá SQL z textu. | N/A | – | Bez nálezu |
| 8 | Logování osobních údajů | Logy obsahují jen technické údaje (vlákna, životní cyklus, název města). Poloha ani tokeny se nelogují. `HttpLoggingInterceptor` jen v DEBUG, úroveň BASIC. `Log.w` ve `VysledekSite.kt` ale logoval zprávy výjimek (adresy serverů) i v release. | Nízká | Log jen při `BuildConfig.DEBUG` | Opraveno |
| 9 | `debuggable="true"` v release | Release merged manifest `debuggable` neobsahuje (ověřeno hledáním), release sestavení je neladitelné. V release je ale vypnutá optimalizace R8 (`optimization.enable = false`). | Nízká | Před vydáním zapnout R8 | Odloženo |
| 10 | Nevalidovaný vstup | `MestaProvider.insert` při chybějících souřadnicích spadl na výjimce a nekontroloval rozsah ani délku názvu. ViewModel název ořezává, kontroluje prázdnost a duplicity. | Střední | Validace názvu (max. 100 znaků) a souřadnic (-90..90, -180..180) | Opraveno |
| 11 | Task hijacking | Manifest nemá vlastní `taskAffinity` ani `launchMode`. | N/A | – | Bez nálezu |
| 12 | Nezabezpečený deep link | Jediný intent filter je `MAIN` / `LAUNCHER`, žádný `VIEW`. | N/A | – | Bez nálezu |
| 13 | Zastaralé závislosti | V `libs.versions.toml` jsou starší `coreKtx` 1.10.1, `activityCompose` 1.8.0 a `espressoCore` 3.5.1. Ostatní knihovny jsou aktuální. Kontrola byla ruční, bez skeneru zranitelností. | Nízká | Aktualizovat před vydáním | Odloženo |
| 14 | Zálohy (navíc) | `allowBackup="true"` s prázdnými šablonovými pravidly: databáze měst mohla jít do cloudové zálohy. | Nízká | `allowBackup="false"` | Opraveno |
| 15 | Sdílené soubory (navíc) | `FileProvider` sdílí jen `cache/export/`, je `exported="false"`, příjemce dostane jednorázové čtecí oprávnění (`FLAG_GRANT_READ_URI_PERMISSION`). CSV obsahuje jen id, město, teplotu. | Nízká | – | Akceptované riziko |

## Co bych přidal v produkci

Aplikace by mluvila s vlastním serverem, který drží klíče a volá cizí API za klienta. Uživatel by se přihlašoval (OAuth/OIDC) a server by kontroloval jeho oprávnění a omezoval počet požadavků. Požadavky by se ověřovaly přes Play Integrity, aby server věděl, že volá pravá aplikace. Spojení by případně používalo certificate pinning. V release bych zapnul R8, podepisoval aplikaci mimo repozitář (klíče v CI, ne v Gitu) a pravidelně skenoval závislosti.

## Proč to pořád není bezpečné (13.2)

Klíč z `local.properties` se při sestavení zkompiluje do třídy `BuildConfig` a tím i do `classes.dex` v APK. Kdokoli si APK stáhne, rozbalí ho jako ZIP a klíč najde obyčejným hledáním textu, což jsem ve cvičení doložil (`docs/13-2-klic-v-apk.png`, nález v `classes2.dex`). `local.properties` chrání klíč jen před Gitem, ne před koncovým uživatelem. R8 zamlžuje názvy tříd a metod, ale textové konstanty nešifruje, takže ani obfuskace klíč neskryje. Na klientské aplikaci proto žádné tajemství nelze udržet: musí ho držet server a aplikace mu dává jen krátkodobý token uživatele. Pokud by klíč unikl, je potřeba ho na serveru zneplatnit a vydat nový, což u klíče zabaleného v rozdaných APK znamená nutit uživatele k aktualizaci.