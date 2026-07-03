# Poker Hand Advisor & Player Profiler

Spring Boot REST aplikacija iznad Drools/KIE baze znanja za savetovanje poker
odluka i profilisanje protivnika (predmet *Sistemi bazirani na znanju*).
Projekat sadrži domenski model, `.drl` pravila, REST API, v1 React UI i JUnit testove.

REST sloj prima trenutno stanje kroz JSON i vraća izvedene činjenice iz Drools
sesije. Dodatni `/api/app/*` sloj čuva UI sesije, run istoriju i strategy
template-e kroz JPA/Flyway perzistenciju.

## Pokretanje

```bash
mvn spring-boot:run
```

Health check:

```bash
curl http://localhost:8080/api/advisor/health
```

Frontend dev server:

```bash
cd frontend
npm install
npm run dev
```

Vite proxy prosleđuje `/api` pozive na `http://localhost:8080`.

Testovi:

```bash
JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64 mvn test
cd frontend && npm run build
```

Zahteva JDK 17+ (testirano na JDK 24). Drools verzija: 10.2.0.
Podrazumevana baza je lokalni H2 fajl u `.local/`; za PostgreSQL pokrenuti sa
profilom `postgres` i `POKER_ADVISOR_DB_*` promenljivama.

## Struktura

```
src/main/java/rs/ftn/sbz/poker/
  app/     — Spring Boot aplikacija i KIE konfiguracija
  api/     — REST kontroler, servis i DTO klase
  model/   — domenske cinjenice (Card, Hand, Board, Player, PlayerStat,
             HandStrength, BoardTexture, SituationCategory, Recommendation, ...)
  event/   — CEP dogadjaji i alerti (PotLost, PlayerAction, TiltAlert, ...)
  util/    — HandEvaluator, DrawDetector, BoardTextureClassifier
             (kombinatorna poker logika, da DRL pravila ostanu jednostavna)

src/main/resources/
  META-INF/kmodule.xml        — dve KIE baze: decisionKB (cloud) i cepKB (stream)
  rules/forwardchaining/      — 3 nivoa ulancavanja (atomic -> situation -> recommendation)
  rules/accumulate/           — statistike protivnika (VPIP, PFR, AF, 3-bet%)
  rules/backwardchaining/     — klasifikacija profila (query isPlayerType)
  rules/cep/                  — temporalna pravila (tilt, heater/cooler, bot, ...)

src/test/java/rs/ftn/sbz/poker/
  ForwardChainingTest, AccumulateTest, BackwardChainingTest, CepTest
```

## Mehanizmi pravila

| Mehanizam | Fajl | Sta radi |
|-----------|------|----------|
| **Forward chaining** | `rules/forwardchaining/*.drl` | Hand+Board → HandStrength, Draw, BoardTexture, PotOdds, SPR → SituationCategory → Recommendation |
| **Accumulate** | `rules/accumulate/opponent-stats.drl` | Racuna VPIP, PFR, 3-bet%, AF i broj ruku nad `PlayedHand`/`Action` cinjenicama |
| **Backward chaining** | `rules/backwardchaining/player-profile.drl` | Upit `isPlayerType(player, type)` dokazuje da protivnik pripada profilu (TAG, LAG, NIT, ...) |
| **CEP** | `rules/cep/realtime.drl` | Tilt, heater/cooler, bot-like ponasanje, style shift, bluff anomaly (stream mode + pseudo clock) |

Forward chaining preporuke i CEP koriste **odvojene KIE baze** (`decisionKB` u
cloud modu, `cepKB` u stream modu sa pseudo clock-om radi testiranja vremena).

## REST API

| Endpoint | Namena |
|----------|--------|
| `POST /api/advisor/recommendation` | Trenutna ruka -> `Recommendation`, hand strength, tekstura, pot odds, SPR, profil/statistike |
| `POST /api/advisor/profile` | Istorija ruku/akcija -> `PlayerStat` i `OpponentProfile` |
| `POST /api/advisor/alerts` | CEP dogadjaji -> tilt/heater/cooler/bot/style-shift/bluff anomalija |
| `GET /api/advisor/health` | Provera da aplikacija radi |

UI workflow endpoint-i:

| Endpoint | Namena |
|----------|--------|
| `GET/POST/PATCH/DELETE /api/app/sessions` | UI sesije |
| `POST /api/app/runs/advice` | Preporuka + persistovan run + template override |
| `POST /api/app/runs/profile` | Profilisanje + persistovan run |
| `POST /api/app/runs/alerts` | CEP alerti + persistovan run |
| `GET /api/app/runs` | Istorija run-ova |
| `GET/POST/PATCH/DELETE /api/app/strategy-templates` | Kontrolisani sizing template-i |
| `GET /api/app/reports/summary` | Agregat za dashboard/report |

Primer preporuke:

```bash
curl -X POST http://localhost:8080/api/advisor/recommendation \
  -H 'Content-Type: application/json' \
  -d '{
    "hero": "Marko",
    "holeCards": ["As", "Ks"],
    "boardCards": ["Ah", "7d", "2c", "Kc"],
    "street": "TURN",
    "position": "BUTTON",
    "pot": 100,
    "stack": 1500,
    "activePlayers": 2,
    "actions": [
      {"player": "Petar", "type": "RAISE", "size": 80, "street": "TURN", "potBefore": 100}
    ],
    "opponentProfiles": [
      {"player": "Petar", "type": "TAG", "confidence": "HIGH"}
    ]
  }'
```

Primer profilisanja i dodatnih statistika:

```bash
curl -X POST http://localhost:8080/api/advisor/profile \
  -H 'Content-Type: application/json' \
  -d '{
    "player": "Petar",
    "playedHands": [
      {"player":"Petar","voluntaryPutIn":true,"preflopRaise":true,"threeBet":false,
       "facedThreeBet":true,"foldedToThreeBet":false,
       "continuationBetOpportunity":true,"continuationBet":true,"wentToShowdown":false}
    ],
    "actions": [
      {"player":"Petar","type":"RAISE","size":80,"street":"FLOP","potBefore":100}
    ]
  }'
```

## Reprodukcija primera iz specifikacije

`ForwardChainingTest.markoExampleProducesRaiseForValue` rekonstruise primer iz
poglavlja 5: Marko (As Ks) na board-u Ah 7d 2c Kc, button, pot 100, Petar (TAG)
raise 80 → sistem zakljucuje `TWO_PAIR_TOP_TWO`, `SEMI_WET`, pot odds ~31%,
`STRONG_VALUE_SPOT` i preporuku **RAISE 250**.

## Napomene

- Poker evaluacija (jacina ruke, draw-ovi, tekstura) je u Java util klasama da bi
  pravila ostala citljiva; pravila pozivaju te funkcije i ubacuju izvedene cinjenice.
- Accumulate statistike su implementirane bez `window:length` (cloud mode) — racunaju
  se nad svim cinjenicama u radnoj memoriji. Implementirano je: VPIP, PFR, AF,
  3-bet%, fold-to-3-bet%, c-bet%, WTSD%, avg raise ratio i HANDS.
