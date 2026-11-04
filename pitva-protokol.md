
# Pitva Kotlin kódu – Lekce 04

## 1. Data class Zapis

### toString()
Kompilátor automaticky vygeneroval metodu toString(),
která vrací textovou reprezentaci objektu
včetně hodnot jeho vlastností.

### equals()
Kompilátor automaticky vygeneroval metodu equals(),
která porovnává hodnoty vlastností mesto, teplota
a poznamka.

Díky tomu lze porovnávat dva objekty podle jejich
obsahu, nikoliv pouze podle jejich identity.

### copy()
Kompilátor automaticky vygeneroval metodu copy(),
která umožňuje vytvořit novou kopii objektu.

Při kopírování můžeme změnit pouze vybrané vlastnosti.
Původní objekt zůstává nezměněný.

Kompilátor také vytvořil pomocnou metodu copy$default(),
která zajišťuje použití původních hodnot u parametrů,
které při volání copy() nezadáme.

Metoda copy$default() používá bitovou masku,
aby zjistila, které parametry nebyly zadány,
a převzala jejich hodnoty z původního objektu.

## 2. Singleton object Prevody

Kotlinový objekt Prevody se při kompilaci převedl
na třídu obsahující statickou instanci INSTANCE.

Konstruktor je private, takže není možné vytvářet
další instance třídy z jiného kódu.

Konstanta ABSOLUTNI_NULA je reprezentována
jako static final double.
## 3.fun Double.zaokrouhlenoNaDesetiny()
public static final double zaokrouhlenoNaDesetiny(double receiver)
## 4.fun prumer(...)
public static final double prumer(List zapisy, Function1 vyber)
## 5.suspend fun nactiPoZdrzeni(...)
public static final Object nactiPoZdrzeni(List zapisy, Continuation completion)

## Odpovědi na otázky
## 1.Kolik metod má třída Zapis?
Třída Zapis má 11 metod, pokud započítáme i syntetickou metodu copy$default, ale ne
konstruktory. Kompilátor automaticky vytvořil gettery, component1() až component3(), copy(),
copy$default(), toString(), hashCode() a equals(). Tyto metody jsem nemusel ručně implementovat.
## 2.Proč má Zapis další konstruktor?
Konstruktor s parametry int a DefaultConstructorMarker vznikl kvůli výchozí hodnotě parametru
poznamka, který má hodnotu prázdného řetězce. Celočíselná bitová maska určuje, které parametry
mají použít výchozí hodnoty. Díky tomu lze při vytváření objektu některé argumenty vynechat.
## 3.Jaký je první parametr zaokrouhlenoNaDesetiny?
Prvním parametrem je hodnota typu double, tedy objekt, na kterém v Kotlinu voláme rozšiřující funkci.
Kompilátor z této funkce vytvořil statickou metodu. Proto rozšiřující funkce nepoužívají virtuální
polymorfní volání podle skutečného typu objektu.
## 4.Jaký typ má druhý parametr prumer?
Druhý parametr je reprezentován typem Function1. To znamená, že Kotlin umí předávat funkce jako
hodnoty, které jsou na JVM reprezentovány objekty implementujícími funkční rozhraní. Funkce se
následně volá metodou invoke().
## 5.Co se stalo s návratovým typem nactiPoZdrzeni?
Původní návratový typ List<Zapis> se v dekompilované metodě změnil na Object a přibyl parametr
Continuation. Funkce totiž může buď vrátit výsledek, nebo signalizovat pozastavení korutiny.
Konstrukce switch a proměnná label slouží k zapamatování místa, odkud má vykonávání po obnovení pokračovat.
