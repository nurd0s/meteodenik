# Lekce 11: tři různé chyby sítě

| # | Jak jsem chybu vyvolal | Výjimka | Důvod v aplikaci | Zpráva pro uživatele |
|---|---|---|---|---|
| 1 | Letadlový režim, nový start aplikace | UnknownHostException | BEZ_PRIPOJENI | Žádné připojení k internetu. Zkontrolujte síť. |
| 2 | Dočasně connectTimeout 1 ms v Sit.kt | SocketTimeoutException | CASOVY_LIMIT | Server neodpověděl včas. Zkuste to znovu. |
| 3 | Dočasně přejmenované pole v DTO (temperature_2mm) | MissingFieldException (SerializationException) | NECEKANA_ODPOVED | Server poslal data v neočekávaném tvaru. |

## Řádky z Logcatu (tag Sit)

1. Volání selhalo: BEZ_PRIPOJENI (UnknownHostException: Unable to resolve host "api.open-meteo.com": No address associated with hostname)
2. Volání selhalo: CASOVY_LIMIT (SocketTimeoutException: failed to connect to api.open-meteo.com/157.90.83.168 (port 443) from /10.0.2.16 (port 48874) after 1ms)
3. Volání selhalo: NECEKANA_ODPOVED (MissingFieldException: Field 'temperature_2mm' is required for type with serial name 'cz.utb.meteodenik.data.AktualniDto', but it was missing at path: $.current)

## Snímky obrazovky

- airplane11_2.png
- timeout11_2.png
- unexpected11_2.png

## Poznámky

- Ve všech třech případech seznam měst zůstal na obrazovce a nahoře se objevilo chybové hlášení s tlačítkem „Zkusit znovu“.
- Po zapnutí sítě tlačítko „Zkusit znovu“ načetlo data (chyba se do paměti repozitáře neukládá, ukládá se jen úspěch).
- Dočasné změny (timeout a název pole v DTO) jsem vrátil zpět.