# DETAILNÍ POPIS: QPlay + Kittnar Gadgets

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

