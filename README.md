# Pizzeria Konštantína Filozofa

Webová aplikácia na objednávanie pizze s rozhraním pre zákazníka, kuchára a kuriéra.

| | |
|---|---|
| Autor | Vladyslav Svider |
| Veľkosť tímu | 1 člen |
| Rozsah | variant A a bonusy *História stavov* a *Opakovanie objednávky* |
| Technológie | Java 25, Spring Boot 4.1 (MVC, Security, Data JPA, Validation), Thymeleaf, MySQL 8 |

## Ukážky

| Domov | Ponuka s filtrom |
|---|---|
| ![Domovská stránka](docs/screenshots/home.jpg) | ![Ponuka pízz s filtrom Odporúčame](docs/screenshots/offer.jpg) |

| Košík | Moje objednávky |
|---|---|
| ![Košík zákazníka](docs/screenshots/cart.jpg) | ![Aktuálne a staršie objednávky zákazníka](docs/screenshots/orders.jpg) |

| Detail objednávky s históriou stavov | Rozvoz pre kuriéra |
|---|---|
| ![Detail pripravenej objednávky](docs/screenshots/order-detail.jpg) | ![Prehľad objednávok pre kuriéra](docs/screenshots/courier-orders.jpg) |

**Prehľad kuchára**, obnovuje sa sám každých 8 sekúnd:

![Prehľad objednávok pre kuchára](docs/screenshots/cook-orders.jpg)

**Na mobile**, pre zákazníka aj kuriéra:

![Detail pizze, stav objednávky a rozvoz na telefóne](docs/screenshots/mobile.jpg)

## 1. Spustenie

### Čo treba mať

- JDK 25 (`java -version`)
- bežiaci MySQL server 8.0, napríklad z balíka MAMP
- pripojenie na internet pri prvom spustení, Maven Wrapper si stiahne Maven aj knižnice

### Stiahnutie projektu

```
git clone https://github.com/Versus1478/WAJ_Pizzeria.git
cd WAJ_Pizzeria
```

Bez Gitu stačí na GitHube zvoliť **Code → Download ZIP** a archív rozbaliť.

### Krok 1: databáza

Stačí importovať jediný súbor, `database/db_full.sql`. Vytvorí databázu `pizzeria` aj s demo dátami.

> **Pozor:** skript najprv zmaže existujúcu databázu s názvom `pizzeria`.

V phpMyAdmin alebo MySQL Workbench otvorte súbor a spustite ho bez predchádzajúceho výberu databázy. V termináli z koreňového priečinka projektu:

```
mysql --default-character-set=utf8mb4 -h 127.0.0.1 -P 8889 -u root -p -e "source database/db_full.sql"
```

Port `8889` platí pre MAMP v macOS, na väčšine ostatných serverov je to `3306`. Rovnaký výsledok dá import `database/create_script.sql` a po ňom `database/demo_data.sql`.

### Krok 2: pripojenie k databáze

Projekt je nastavený na MAMP v macOS. Pri inom serveri upravte súbor `src/main/resources/application.properties`. Zvyčajné hodnoty:

| Server | Port | Používateľ | Heslo |
|---|---|---|---|
| MAMP v macOS (predvolené) | `8889` | `root` | `root` |
| MAMP vo Windows | `3306` | `root` | `root` |
| MySQL Server | `3306` | `root` | zvolené pri inštalácii |
| XAMPP | `3306` | `root` | prázdne |

Port sa mení v `spring.datasource.url` za textom `localhost:`, prihlasovacie údaje v `spring.datasource.username` a `spring.datasource.password`.

XAMPP obsahuje MariaDB namiesto MySQL a aplikácia na ňom nebola overená, preto odporúčam MySQL 8.

### Krok 3: aplikácia

macOS a Linux:

```
sh mvnw spring-boot:run
```

Windows:

```
.\mvnw.cmd spring-boot:run
```

V IntelliJ IDEA stačí otvoriť priečinok projektu a spustiť triedu `PizzeriaApplication`.

Aplikácia beží na adrese <http://localhost:8080>.

### Keď sa niečo nepodarí

| Prejav | Riešenie |
|---|---|
| `Communications link failure` | MySQL nebeží alebo nesedí port v `application.properties` |
| `Access denied for user` | nesprávne meno alebo heslo k databáze |
| `Unknown database 'pizzeria'` | chýba import z kroku 1 |
| `release version 25 not supported` | Maven používa staršiu Javu, nastavte `JAVA_HOME` na JDK 25 |
| `Port 8080 was already in use` | ukončite druhý program na porte 8080 |

## 2. Demo účty

Všetky účty majú heslo `Pizza2026!`.

| E-mail | Rola | Meno |
|---|---|---|
| `zakaznik1@pizzeria.sk` | zákazník | Ján Novák |
| `zakaznik2@pizzeria.sk` | zákazník | Mária Kováčová |
| `kuchar1@pizzeria.sk` | kuchár/manažér | Peter Varga |
| `kuchar2@pizzeria.sk` | kuchár/manažér | Eva Horváthová |
| `kurier1@pizzeria.sk` | kuriér | Tomáš Baláž |
| `kurier2@pizzeria.sk` | kuriér | Lucia Molnárová |

Registráciou vzniká vždy zákaznícky účet.

## 3. Overenie hlavných funkcií

Postup nadväzuje na čerstvo importované demo dáta. Časy rozpracovaných objednávok č. 5 až 8 sa počítajú od okamihu importu, preto je dobré databázu naimportovať tesne pred testovaním. Opakovaným importom sa všetko vráti do pôvodného stavu.

Viac rolí naraz sa najľahšie skúša v dvoch prehliadačoch alebo v anonymnom okne.

### Návštevník

1. V časti **Ponuka** vyhľadajte `mar`, nájde sa Di Mare a Margherita. Po pridaní filtra **Vegetariánska** zostane len Margherita.
2. Otvorte detail pizze, napríklad `/ponuka/margherita`. Ukáže zloženie, veľkosti a ceny.
3. V registrácii odošlite neplatné údaje. Chyby sa zobrazia pri poliach a vyplnené hodnoty zostanú, okrem hesla.
4. Po prihlásení sa zákazník dostane na úvod, kuchár na objednávky a kuriér na rozvoz.

### Zákazník: `zakaznik1@pizzeria.sk`

1. V košíku sú pripravené tri položky za 36,80 €. Každá má vlastnú krabicu: šípkami alebo potiahnutím medzi nimi listujte. Tlačidlami − a + zmeňte množstvo, položku odstráňte alebo pridajte ďalšiu z ponuky.
2. Prejdite k objednávke a skúste kód, ktorý neprejde: `ZLAVA-J7K2M9` je už použitý a `ZLAVA-Q4W8R1` patrí inému zákazníkovi. Mesto `Bratislava` formulár odmietne, lebo sa rozváža iba po Nitre.
3. Objednajte s platným kódom `ZLAVA-B5N3T6`. Stránka ho sama ponúkne a kliknutím sa vyplní. Pri pôvodnom obsahu košíka je zľava 3,68 € a výsledná cena 33,12 €.
4. V časti **Moje objednávky** otvorte objednávku č. 1. Vidno na nej históriu stavov s časom a menom.
5. Tlačidlom **Objednať znova** sa jej pizze vložia do košíka za súčasné ceny.
6. Zrušte objednávku z kroku 3. Cena v nej zostane, kód sa uvoľní na ďalšie použitie. Objednávka, ktorú už prevzal kuchár, sa zrušiť nedá.
7. V profile upravte údaje a zmeňte heslo. Adresa v starších objednávkach sa tým nezmení. Účet budete ešte potrebovať, preto heslo vráťte na pôvodné.
8. Otvorte objednávku č. 8 a nechajte ju na obrazovke. Keď ju v druhom okne prevezme kuchár, stav sa do 8 sekúnd zmení aj u zákazníka.

### Kuchár: `kuchar1@pizzeria.sk`

1. V časti **Objednávky** prevezmite objednávku č. 8 a označte ju ako hotovú. Objednávku č. 7 pripravuje `kuchar2`, preto ju dokončiť nemôžete.
2. Nechajte prehľad otvorený a v druhom okne vytvorte objednávku ako zákazník. Do 8 sekúnd sa objaví aj s upozornením, bez obnovenia stránky.
3. V časti **Správa ponuky** vytvorte alebo upravte pizzu, jej veľkosti, ceny, ingrediencie a štítky.
4. Vyraďte pizzu Hawai. Z ponuky zmizne, no v objednávke č. 1 zostane so svojou cenou. V skupine **Vyradené** ju ikonou šípok vrátite späť.
5. Na kartách **Ingrediencie** a **Štítky** pridajte novú položku, upravte ju a zmažte. Pri položke, ktorú niektorá pizza používa, ikona koša chýba a server jej zmazanie odmietne.
6. Skúste ingredienciu označiť ako vegánsku, ale nie vegetariánsku. Aplikácia ju neuloží.

### Kuriér: `kurier1@pizzeria.sk`

1. V časti **Rozvoz** je objednávka č. 5 už na ceste a č. 6 čaká na vyzdvihnutie. Rozhranie je prispôsobené mobilu, telefón a adresa sa dajú otvoriť ťuknutím.
2. Prevezmite č. 6 a označte ju ako doručenú. `zakaznik1` potom uvidí v jej detaile nový zľavový kód.

### Oprávnenia a chybové stránky

| Prihlásený ako | Adresa | Výsledok |
|---|---|---|
| nikto | `/kosik` | presmerovanie na prihlásenie |
| `zakaznik1` | `/kuchar/objednavky` | 403 |
| `zakaznik1` | `/objednavky/2` (cudzia objednávka) | 404 |
| `zakaznik1` | `/objednavky/abc` | 400 |
| ktokoľvek | `/ponuka/neexistuje` | 404 |

## 4. Pravidlá objednávky

![Stavy objednávky od vytvorenia po doručenie](docs/diagrams/order-states.svg)

- Kuchár prevezme novú objednávku a dokončiť ju môže len on. Rovnako to platí pre kuriéra a doručenie.
- Zrušiť objednávku môže iba jej zákazník, kým je v stave Nová. Suma v zrušenej objednávke zostáva.
- Cenu počíta server. Názov pizze, veľkosť, cena a kontaktné údaje sa do objednávky ukladajú ako kópia, takže neskoršie zmeny ju neovplyvnia.
- Po doručení získa zákazník jednorazový kód na zľavu 10 %. Platí len pre jeho účet.
- Rozváža sa iba po Nitre. Objednávku do iného mesta alebo s iným PSČ ako 949 a 950 formulár odmietne.
- Platí sa pri prevzatí, v hotovosti alebo kartou.

## 5. Databáza

![E-R diagram databázy](database/erd.png)

Databáza má 15 tabuliek, z toho 3 spojovacie (`user_role`, `pizza_ingredient`, `pizza_tag`).

| Súbor | Obsah |
|---|---|
| `database/create_script.sql` | tabuľky bez dát |
| `database/demo_data.sql` | demo dáta |
| `database/db_full.sql` | tabuľky aj demo dáta |
| `database/erd.png` | diagram v plnej veľkosti |
| `database/pizzeria.mwb` | model pre MySQL Workbench |

Niekoľko rozhodnutí v návrhu:

- **Kópia údajov v objednávke.** `order_item` má vlastný názov, veľkosť a cenu, `orders` vlastné meno, kontakt a adresu. Úprava pizze alebo profilu preto starú objednávku nezmení.
- **Vyradenie namiesto zmazania.** Pizza dostane čas v stĺpci `deleted_at`. Z ponuky zmizne, väzby na objednávky ostanú a dá sa vrátiť späť.
- **Pravidlá aj v databáze.** `CHECK` stráži kladné ceny, množstvo 1 až 20 a súčet objednávky. `UNIQUE` na stĺpci `used_discount_code` nedovolí použiť zľavový kód dvakrát.

## 6. Architektúra

![Cesta požiadavky cez vrstvy aplikácie](docs/diagrams/architecture.svg)

- **Controller** prijme požiadavku, skontroluje formulárové DTO a vyberie šablónu.
- **Service** obsahuje biznis pravidlá, transakcie a prevod medzi entitami a DTO. Roly overuje anotáciou `@PreAuthorize`, nezávisle od pravidiel pre URL.
- **Repository** pristupuje k databáze cez Spring Data JPA.

Pri odoslaní objednávky sa košík v databáze zamkne, takže dve súčasné odoslania nevytvoria dve objednávky. Rovnako si jednu objednávku nemôžu prevziať dvaja kuchári ani dvaja kuriéri.

## 7. Kde čo nájsť

Triedy sú v `src/main/java/sk/ukf/pizzeria`, šablóny v `src/main/resources/templates`.

| Oblasť | Hlavné súbory |
|---|---|
| Prihlásenie, roly, CSRF | `SecurityConfig`, `AppUserDetailsService`, `LoginSuccessHandler` |
| Registrácia, profil, heslo | `AuthController`, `ProfileController`, `UserService` |
| Úvod: odporúčané, najčastejšie objednávané | `HomeController`, `PizzaService` |
| Ponuka, vyhľadávanie, detail | `MenuController`, `PizzaService`, `PizzaRepository` |
| Správa pizze, ingrediencií a štítkov | `PizzaManagementService`, `IngredientService`, `TagService` |
| Košík a opakovanie objednávky | `CartController`, `CartService` |
| Objednávka, výpočet ceny, zľavový kód | `OrderController`, `OrderService` |
| Práca kuchára a kuriéra | `CookOrderService`, `CourierOrderService` |
| Obnova prehľadu a stavu objednávky bez načítania stránky | `static/js/order-board.js`, `static/js/order-tracker.js` |
| Listovanie krabicami a zmena množstva v košíku | `cart/cart.html`, `static/js/cart.js` |
| História stavov | `OrderStatusHistory`, `order/order-detail.html` |
| Chybové stránky | `GlobalExceptionHandler`, `error/` |
