# Lekce 10.1: sdílení CSV

Tlačítko Sdílet v horní liště otevře systémové sdílení se souborem meteodenik.csv
(screenshot 10-1-share-sheet.png). Soubor se zapisuje na Dispatchers.IO do privátní
cache a sdílí přes FileProvider (content:// adresa, jen čtení).

Na emulátoru nejsem přihlášený k Google účtu, proto jsem nemohl dokončit odeslání
do Gmailu nebo Disku. Obsah souboru jsem ověřil přímo z privátní cache přes adb
(10-1-meteodenik.csv): hlavička id;mesto;teplota, jeden řádek na město, diakritika
v pořádku (soubor má 54 bajtů, což odpovídá UTF-8 s diakritikou).