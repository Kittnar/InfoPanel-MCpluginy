# QPlay + Kittnar Gadgets — monorepo

Kompletní hráčský infopanel (podle přiloženého screenshotu) propojený s Minecraft
serverem, plus samostatný originální gadget systém **Kittnar** pro rybářsky
laděný server. Dva nezávislé, ale technologicky příbuzné projekty v jednom repu.

```
qplay/
├── db/schema.sql          Sdílené MySQL schéma pro qplay-plugin + qplay-api
├── docker-compose.yml     MySQL + Adminer pro lokální vývoj
├── qplay-plugin/          Paper plugin (Java) - hráčská data, ekonomika, VIP
├── qplay-api/             Spring Boot REST API - auth, panelové operace
├── qplay-web/             Next.js frontend - webový panel (viz screenshot)
└── kittnar-gadgets/       Paper plugin (Java) - originální kosmetické gadgety
```

## Jak to zapadá dohromady

```
Hráč ve hře  ──►  qplay-plugin  ──┐
                                    ├──►  MySQL (db/schema.sql)  ◄──►  qplay-api  ◄──►  qplay-web  ◄──  Hráč v prohlížeči
Admin ve hře ──►  qplay-plugin  ──┘
```

`qplay-plugin` je "mozek" pro živá herní data (poslední přihlášení, IP,
playtime, coins/crates přes herní příkazy). `qplay-api` je "mozek 2" pro
panelové operace (přihlášení, změna hesla/nicku, aktivace VIP kódů, přepínače
soukromí). Oba čtou/píší do stejné databáze, takže se změny projeví okamžitě
na obou stranách bez nutnosti pluginy propojovat napřímo.

`kittnar-gadgets` je samostatný produkt s vlastním úložištěm (SQLite by
default) a vlastním REST API - nezávislý na QPlay, viz sekce níže.

## Rychlý start (lokální vývoj)

```bash
# 1) Databáze
docker compose up -d
# -> MySQL na localhost:3306 (uživatel/heslo: qplay/qplay), Adminer na :8081

# 2) Backend API
cd qplay-api
./gradlew bootRun
# -> běží na localhost:8080

# 3) Frontend
cd qplay-web
cp .env.example .env.local
npm install
npm run dev
# -> běží na localhost:3000, přihlas se demo účtem mail@mail.com / changeme123

# 4) Herní plugin (volitelné, jen pokud máš rozjetý testovací Paper server)
cd qplay-plugin
./gradlew build
# -> qplay-plugin/build/libs/qplay-plugin-1.0.0.jar zkopíruj do plugins/ na serveru
#    a uprav plugins/QPlay/config.yml podle svého DB připojení
```

`npm run build` a `npm run lint` pro `qplay-web` jsou v tomto repu **ověřené a
procházející** (viz sekce "Co bylo a nebylo ověřeno" níže).

## Co je hotové

Celá navigace ze zadání je hotová, propojená s databází/Minecraftem a
neobsahuje žádné "coming soon" zástupné obrazovky:

- **Přihlášení a účet** - email/heslo → JWT v httpOnly cookie, session je
  vedená v DB (`panel_sessions`) a dá se kdykoliv serverově zneplatnit, změna
  nicku/hesla, aktivace VIP kódu
- **Domů** - přesně podle screenshotu: základní informace, VIP status,
  coins/crates, IP, časy přihlášení, playtime, 3 živě klikatelné přepínače
  soukromí
- **Tickety** - založení ticketu z panelu i příkazem `/ticket` ve hře, vlákno
  zpráv hráč↔staff, hodnocení uzavřeného ticketu; admin pohled **Tickety -
  Admin** s přiřazováním, odpovídáním a uzavíráním
- **Blacklist / Unbany / Lookup** - přehled aktivních banů a mutů, jejich
  rušení s důvodem, vyhledání hráče podle nicku/UUID s celou historií
  (profil, role, bany, audit log); ve hře `/ban`, `/tempban`, `/unban`,
  `/mute`, `/tempmute`, `/unmute`, `/lookup` reálně vynucené listenery při
  loginu/chatu
- **Anketa** - hlasování s uzavíráním a živými výsledky v procentech
- **Hodnocení** - žebříček staffu podle průměrného hodnocení z ticketů
- **Zprávy** - interní mailbox mezi hráči/staffem
- **Omluvenky** - nahlášení a potvrzování absence staffu
- **Statistiky** - denní/měsíční přehled staff aktivit + žebříčky coins/playtime
- **Odměny** - napojené na `staff_daily_stats`, plní se automaticky z
  ostatních modulů (tickety, bany, muty, hodnocení...)
- **VIP Kód generátor** a **Sessiony** - administrace VIP kódů a aktivních
  panelových přihlášení (včetně ručního odhlášení)
- **Servery** - hostingová konzole 1:1 podle přiloženého UI: stav, UUID,
  host/IP, autostart, verze agenta/Javy, čas startu a uptime, tlačítka
  Graceful shutdown/Suspend/Start/Shutdown/Kill/Delete, živá konzole s
  odesíláním příkazů přes RCON a tail logu ze souboru na disku
- **Obchod** - nákup VIP dní a crates za herní coiny (interní ekonomika, žádná
  platební brána)
- **Dárková poukázka** - hráč věnuje část svých coinů/crates jinému hráči
  formou vygenerovaného kódu, který si druhý hráč sám uplatní
- **Changelog** - novinky publikované adminy, čtou všichni hráči

Všechny moduly respektují rolový model (Hráč/VIP/Helper/Moderátor/Admin/
Majitel) jak na backendu (`@PreAuthorize`), tak v navigaci panelu.

## Technická část (a jejich důvody)

- **Minecraft/Paper verze:** Mojang od roku 2026 přešel na verzování
  rok.vydání (26.1, 26.2...). `qplay-plugin` i `kittnar-gadgets` cílí na
  nejnovější `io.papermc.paper:paper-api:26.2.build.+`, přesně podle aktuální
  oficiální dokumentace PaperMC. To reálně vyžaduje **JDK 25** pro překlad
  (Paper to tak sami dokumentují) - `build.gradle.kts` proto nastavuje Gradle
  toolchain na Javu 25 s automatickým stažením přes foojay resolver, pokud ji
  nemáš lokálně nainstalovanou.
- **plugin.yml místo paper-plugin.yml:** Paper nově preferuje `paper-plugin.yml`
  s Brigadier/lifecycle API pro příkazy. Zvolili jsme klasický (stále plně
  podporovaný) `plugin.yml` + `CommandExecutor/TabCompleter` - je stabilnější,
  má rozsáhlejší dokumentaci a menší riziko API nesrovnalostí.
- **qplay-api na Javě 21 (LTS), ne 25:** Spring Boot ekosystém je nejlépe
  odzkoušený na LTS verzích; není důvod tahat webový backend na stejnou
  bleeding-edge verzi jako herní plugin.
- **Kittnar REST API bez Javalin/Jettty:** vestavěný `com.sun.net.httpserver.HttpServer`
  z JDK - v shadovaném Minecraft pluginu běžně dochází ke konfliktům
  classloaderů mezi plným web frameworkem a serverem/jinými pluginy, vestavěné
  API v JDK toto riziko úplně odstraňuje.
- **BFF vzor na frontendu:** `qplay-web` nikdy nevolá `qplay-api` přímo z
  prohlížeče - jde přes Next.js Server Actions/Server Components, které JWT
  cookie přeposílají server-to-server. Prohlížeč tak komunikuje jen s jedním
  originem, žádné CORS s cookies přes cizí doménu.

## Co bylo a nebylo ověřeno

Vývojové prostředí, ve kterém repo vzniklo, nemělo přístup k Maven Central
ani k PaperMC/MySQL/Spring repozitářům (jen k `npm`, `pypi` a pár dalším
registrům) - `qplay-plugin`, `qplay-api` a `kittnar-gadgets` proto **nešlo na
místě reálně zkompilovat ani spustit testy**. Kód drží přesně zavedené
Paper/Spring/JDK API vzory, ale první `./gradlew build` u tebe je nutný krok,
ne formalita - počítej s drobným doladěním (typicky přesné názvy `Particle`
konstant nebo verze `paper-api` artefaktu, pokud Paper mezitím API upravili).

Naproti tomu `qplay-web` (Next.js) **byl reálně zkompilovaný, typechecknutý a
prolintovaný** (`npm run build` + `npm run lint`, oboje bez chyb, včetně všech
nově přidaných modulů) - to je tedy ověřená, hotová část.

## Kittnar Gadgets

Samostatný produkt pro rybářsky/mořeplavecky laděný server: **originální
design, vlastní API, vlastní značka "Kittnar"**, žádný kód ani assety
odjinud nepřebírá.

8 originálních gadgetů: Rybářský deštník (glide efekt), Perleťová bublina
(bublinkový trail), Volání delfína (dočasný neškodný společník), Lahev se
vzkazem (hozitelný vizuální efekt s náhodnou zprávou), Síťové konfety
(barevná exploze), Rybářský tanec (emote), Svítící návnada (self-glow) a
Kotva na zádech (komediální "těžká kotva").

- `/gadgets` otevře GUI menu (majetek + výběr aktivního gadgetu)
- Fyzická položka "Kittnar Gadget Box" v hotbaru aktivuje pravým klikem
  aktuálně vybavený gadget (respektuje cooldown)
- `/kittnar unlock <hráč> <gadget>` pro adminy/budoucí obchod
- Vestavěné REST API (`config.yml: api.port`, výchozí 8090) s `X-API-Key`
  autentizací - `GET /api/gadgets` (katalog), `GET /api/players/{uuid}/gadgets`,
  `POST /api/players/{uuid}/gadgets/{id}/unlock`, `.../equip` - připraveno
  pro budoucí napojení na webový obchod, ať ho postavíš v čemkoliv.
- Úložiště: SQLite (`data.db` v datové složce pluginu, zero-config) nebo MySQL
  přepnutím `storage.type` v `config.yml`.

## DALŠÍ INFORMACE, VÝVOJ DO BUDOUCNA A ZÁMĚR:

1. Spusť `./gradlew build` u obou Java projektů a oprav, co ti Gradle nahlásí
   (viz sekce výše - realisticky drobnosti).
2. Nahraď demo JWT/API klíče v `application.yml` / `config.yml` skutečnými
   tajnými hodnotami přes environment proměnné (`QPLAY_JWT_SECRET`,
   `KITTNAR_API_KEY`) - v repu jsou jen bezpečné placeholdery.
3. Než půjde cokoliv do testování, přidej testy (JUnit skeleton je připravený
   v `qplay-api/build.gradle.kts`) a promysli GeoIP ověření pro přepínač
   "Přístup z cizích zemí" (v `AuthService` je pro něj připravený hook).
