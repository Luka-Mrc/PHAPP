# Dokumentacija — Poker Hand Advisor & Player Profiler (Drools baza znanja)

Predmet: *Sistemi bazirani na znanju*, 2025/2026.
Autor: Luka Marić RA 154/2022

Ovaj dokument opisuje **šta je implementirano** i **kako sistem radi**. Implementiran
je Spring Boot REST backend iznad baze znanja: domenski model, `.drl` pravila,
servisni sloj, REST kontroler i JUnit testovi. PostgreSQL perzistencija i
Angular/React frontend nisu deo ove verzije.

---

## 1. Pregled

Sistem pretvara JSON opis poker ruke i istorije protivnika u **eksplicitnu preporuku
akcije** (fold / check / call / raise sa veličinom), uz **profil protivnika** i
**upozorenja u realnom vremenu**. REST sloj kreira novu Drools sesiju po zahtevu,
ubacuje činjenice i vraća izvedene činjenice kao odgovor. Realizovan je kroz četiri
Drools mehanizma:

1. **Forward chaining** — lančano zaključivanje od karata do preporuke (3 nivoa).
2. **Accumulate** — računanje statistika protivnika (VPIP, PFR, AF, 3-bet%,
   fold-to-3-bet%, c-bet%, WTSD%, avg raise ratio).
3. **Backward chaining** — dokazivanje da protivnik pripada profilu (`isPlayerType`).
4. **CEP** — detekcija obrazaca kroz vreme (tilt, heater/cooler, bot, style shift, bluff anomaly).

### Tehnologije

| Komponenta | Izbor |
|---|---|
| Rule engine | Drools / KIE 10.2.0 |
| Aplikativni sloj | Spring Boot REST |
| Jezik | Java (release 17, pokrenuto na JDK 24) |
| Build | Maven |
| Testovi | JUnit 5 (Jupiter) + Drools KieSession |

---

## 2. Arhitektura i tok zaključivanja

```
        ULAZNE ČINJENICE                      IZVEDENE ČINJENICE                 IZLAZ
  Hand, Board, Position, Pot,      NIVO 1   HandStrength, Draw,
  Stack, Action, OpponentProfile  ───────▶  BoardTexture, PotOdds, SPR
                                                     │
                                            NIVO 2   ▼
                                            SituationCategory  ──┐
                                                                 │  NIVO 3
                                                                 ▼
                                                          Recommendation  ──▶  PREPORUKA + OBRAZLOŽENJE

  Player + PlayedHand + Action  ──(accumulate)──▶  PlayerStat (VPIP/PFR/AF/3bet/F3B/CBET/WTSD/AVG/HANDS)
                                                          │
                                            (backward chaining: isPlayerType)
                                                          ▼
                                                   OpponentProfile  ──▶  PROFIL + POUZDANOST

  PotLost / PotWon / PlayerAction / ShowdownEvent  ──(CEP, stream)──▶  TiltAlert / Heater / Cooler /
  (tok događaja u vremenu)                                              Suspicious / StyleShift / BluffAnomaly
```

Sistem koristi **dve KIE baze** (vidi `kmodule.xml`):

- `decisionKB` — *cloud* mod; sadrži forward chaining, accumulate i backward chaining.
- `cepKB` — *stream* mod sa *pseudo clock*-om; sadrži CEP pravila (vremenska dimenzija,
  testovi mogu ručno da pomeraju vreme).

### REST tok

Spring Boot aplikacija iz paketa `app/` izlaže REST API preko `PokerAdvisorController`:

| Endpoint | Ulaz | Izlaz |
|---|---|---|
| `GET /api/advisor/health` | - | status aplikacije |
| `POST /api/advisor/recommendation` | trenutna ruka, board, pot, akcije, profili/statistike | preporuka, izvedene činjenice i statistike |
| `POST /api/advisor/profile` | istorijske ruke i akcije jednog igrača | `PlayerStat` mapa i `OpponentProfile` |
| `POST /api/advisor/alerts` | CEP događaji i opcione statistike | liste alert činjenica |

Svaki zahtev dobija novu `KieSession`, tako da radna memorija ne curi između poziva.
Za CEP endpoint događaji se sortiraju po timestamp-u i pseudo clock se pomera do
vremena događaja pre umetanja činjenice.

---

## 3. Struktura projekta

```
PHAPP/
├── pom.xml                         Maven konfiguracija (Drools 10.2.0, JUnit 5)
├── README.md                       Kratko uputstvo
├── DOKUMENTACIJA.md                Ovaj dokument
├── src/main/java/rs/ftn/sbz/poker/
│   ├── app/                        Spring Boot aplikacija i KIE konfiguracija
│   ├── api/                        REST kontroler, servis i DTO klase
│   ├── model/                      Domenske činjenice (32 klase/enuma)
│   ├── event/                      CEP događaji i alerti (9 klasa)
│   └── util/                       Poker logika u Javi (3 klase)
├── src/main/resources/
│   ├── META-INF/kmodule.xml        Definicija KIE baza i sesija
│   └── rules/
│       ├── forwardchaining/01-atomic.drl
│       ├── forwardchaining/02-situation.drl
│       ├── forwardchaining/03-recommendation.drl
│       ├── accumulate/opponent-stats.drl
│       ├── backwardchaining/player-profile.drl
│       └── cep/realtime.drl
└── src/test/java/rs/ftn/sbz/poker/
    ├── TestSupport.java            Pomoćne metode za čitanje činjenica
    ├── ForwardChainingTest.java
    ├── AccumulateTest.java
    ├── BackwardChainingTest.java
    └── CepTest.java
```

---

## 4. Domenski model (`model/`)

### Osnovni tipovi (enumi)

| Tip | Vrednosti |
|---|---|
| `Suit` | HEARTS(h), DIAMONDS(d), CLUBS(c), SPADES(s) |
| `Rank` | TWO..ACE, sa numeričkom vrednošću 2..14 (T=10, A=14) |
| `Street` | PREFLOP, FLOP, TURN, RIVER |
| `PositionType` | EARLY, MIDDLE, LATE, BUTTON, BLINDS |
| `ActionType` | FOLD, CHECK, CALL, BET, RAISE |
| `HandCategory` | HIGH_CARD … ROYAL_FLUSH (sa `strength` rangom), uključujući `TWO_PAIR_TOP_TWO` |
| `DrawType` | FLUSH_DRAW, OPEN_ENDED_STRAIGHT_DRAW, GUTSHOT, COMBO_DRAW |
| `TextureType` | DRY, SEMI_WET, WET |
| `SpotType` | STRONG_VALUE_SPOT, SEMI_BLUFF_SPOT, BLUFF_CATCH_SPOT, TRAP_SPOT, FOLD_SPOT |
| `ProfileType` | TAG, LAG, NIT, CALLING_STATION, MANIAC, UNKNOWN |
| `Confidence` | LOW, MEDIUM, HIGH |

### Ulazne činjenice

| Klasa | Polja | Uloga |
|---|---|---|
| `Card` | rank, suit | Jedna karta; `Card.of("As")` parsira oznaku |
| `Hand` | player, cards | Hole karte; `Hand.of("Marko","As","Ks")` |
| `Board` | cards, street | Zajedničke karte; `Board.of(Street.TURN,"Ah","7d",...)` |
| `Position` | player, type | Pozicija igrača |
| `Pot` | size | Veličina pota |
| `Stack` | player, size | Stack igrača |
| `Action` | player, type, size, street, voluntary | Akcija u ruci (forward + accumulate) |
| `Player` | name | „Seme" za accumulate i backward chaining |
| `PlayedHand` | player, voluntaryPutIn, preflopRaise, threeBet | Sažeta istorijska ruka (za statistike) |
| `TableState` | activePlayers | Broj aktivnih igrača |
| `ProfileRange` | profile, stat, min, max | Opseg statistike po profilu (domensko znanje) |
| `BluffFrequencyAnomaly` | player | Oznaka da protivnik često blefira |

### Izvedene činjenice (umeću ih pravila)

| Klasa | Polja | Umeće |
|---|---|---|
| `HandStrength` | player, category | Forward nivo 1 |
| `Draw` | player, type | Forward nivo 1 |
| `BoardTexture` | type, flushDrawPossible, paired, monotone, twoTone, connected | Forward nivo 1 |
| `PotOdds` | requiredEquity (0..1) | Forward nivo 1 |
| `StackToPotRatio` | player, spr | Forward nivo 1 |
| `SituationCategory` | player, type (SpotType) | Forward nivo 2 |
| `Recommendation` | player, action, size, explanation | Forward nivo 3 |
| `PlayerStat` | player, name, value | Accumulate |
| `OpponentProfile` | player, type, confidence | Backward chaining |

### Događaji i alerti (`event/`)

`PotLost`, `PotWon`, `PlayerAction`, `ShowdownEvent` (svi sa `ts` poljem kao
vremenskom oznakom, deklarisani kao `@role(event)` u CEP pravilima); alerti
`TiltAlert`, `HeaterAlert`, `CoolerAlert`, `SuspiciousBehaviorAlert`, `OpponentStyleShift`.

---

## 5. Pomoćne klase (`util/`)

Kombinatorna poker logika je izdvojena u Javu da bi pravila ostala čitljiva — pravila
samo pozovu funkciju i umetnu rezultat kao činjenicu.

- **`HandEvaluator.evaluate(hand, board)`** — od 5–7 karata određuje `HandCategory`.
  Broji vrednosti i boje, detektuje flush, straight (uključujući wheel A-2-3-4-5),
  straight flush, kare, ful, trojku, dva para, par. Posebno prepoznaje
  `TWO_PAIR_TOP_TWO` (dva najjača para korisnika odgovaraju dvema najvišim kartama na boardu).
- **`DrawDetector.detect(hand, board)`** — flush draw (4 iste boje), open-ended
  straight draw (4 uzastopne otvorene na obe strane), gutshot (prozor od 5 sa tačno 4
  prisutne), i combo draw (flush draw + straight draw).
- **`BoardTextureClassifier.classify(board)`** — računa monotone/two-tone/paired/
  connected i klasifikuje teksturu u DRY / SEMI_WET / WET.

---

## 6. Pravila

### 6.1. Forward chaining — preporuka akcije

Tri nivoa ulančavanja; svako pravilo viđa činjenice koje je prethodni nivo umetnuo.
Sva pravila imaju `not <izlaz>(player == ...)` zaštitu da se ne aktiviraju više puta.

**Nivo 1 — atomski zaključci** (`01-atomic.drl`)

| Pravilo | Kada | Umeće |
|---|---|---|
| `EvaluateHandStrength` | postoje Hand + Board | `HandStrength` (poziv `HandEvaluator`) |
| `DetectDraws` | postoje Hand + Board | `Draw` činjenice (poziv `DrawDetector`) |
| `ClassifyBoardTexture` | postoji Board | `BoardTexture` (poziv `BoardTextureClassifier`) |
| `ComputePotOdds` | Pot + Action(BET/RAISE) | `PotOdds` = toCall / (pot + 2·toCall) |
| `ComputeStackToPotRatio` | Pot + Stack | `StackToPotRatio` = stack / pot |

**Nivo 2 — kategorija situacije** (`02-situation.drl`) — salience određuje prioritet
kad se više spotova poklopi (trap > value > semi-bluff/bluff-catch > fold):

| Pravilo | Uslovi (skraćeno) | Spot |
|---|---|---|
| `IdentifyTrapSpot` (50) | nut ruka (ful+) na DRY boardu | TRAP_SPOT |
| `IdentifyValueSpot` (40) | jaka made hand + pozicija + DRY/SEMI_WET + profil protivnika | STRONG_VALUE_SPOT |
| `IdentifySemiBluffSpot` (30) | draw + pozicija + ≤2 igrača | SEMI_BLUFF_SPOT |
| `IdentifyBluffCatchSpot` (30) | par/dva para + protivnik blefira (`BluffFrequencyAnomaly`) | BLUFF_CATCH_SPOT |
| `IdentifyFoldSpot` (20) | high card bez draw-a protiv agresije TAG/NIT | FOLD_SPOT |

**Nivo 3 — finalna preporuka** (`03-recommendation.drl`)

| Pravilo | Spot | Preporuka |
|---|---|---|
| `RaiseForValueOnStrongSpot` | value + pozicija + SEMI_WET | RAISE ~2.5× pot |
| `SmallValueBetOnDryBoard` | value + DRY | BET ~0.33× pot |
| `MinRaiseSemiBluff` | semi-bluff + SPR > 4 | RAISE ~2× pot |
| `CallAsBluffCatch` | bluff catch | CALL |
| `CheckTrapOnTrapSpot` | trap | CHECK |
| `FoldOnFoldSpot` | fold | FOLD |

### 6.2. Accumulate — statistike protivnika

`opponent-stats.drl` računa, za svakog `Player`-a, statistike preko `from accumulate`
nad `PlayedHand` i `Action` činjenicama:

- **VPIP** = `count(PlayedHand voluntaryPutIn) / count(PlayedHand) · 100`
- **PFR** = `count(PlayedHand preflopRaise) / count(PlayedHand) · 100`
- **3-bet%** = `count(PlayedHand threeBet) / count(PlayedHand) · 100`
- **Fold-to-3-bet%** = `count(facedThreeBet && foldedToThreeBet) / count(facedThreeBet) · 100`
- **C-bet%** = `count(continuationBetOpportunity && continuationBet) / count(continuationBetOpportunity) · 100`
- **WTSD%** = `count(wentToShowdown) / count(PlayedHand) · 100`
- **AF** = `count(Action BET/RAISE) / count(Action CALL)`
- **Avg raise ratio** = `average(Action.size / Action.potBefore)` za raise akcije
- **HANDS** = `count(PlayedHand)` (broj ruku → pouzdanost profila)

VPIP/PFR/3-bet/WTSD zahtevaju ≥ 10 ruku; AF zahteva bar jedan call, a procenti
zasnovani na prilikama zahtevaju bar jednu takvu priliku.
Rezultati se umeću kao `PlayerStat(player, name, value)`.

> Napomena: koristi se accumulate **bez** `window:length` (cloud mod) — računa nad svim
> činjenicama u radnoj memoriji. Varijanta sa sliding window-om iz specifikacije zahteva
> stream mod i `@role(event)` na istorijskim činjenicama.

### 6.3. Backward chaining — klasifikacija profila

`player-profile.drl` koristi Drools **upite sa neuvezanim argumentom** (pravo backward
chaining-a). Pravilo `Init profile ranges` prvo umeće `ProfileRange` činjenice (domensko
znanje — opsezi VPIP/PFR/AF za svaki profil).

Upiti:

```
query isPlayerType(pName, pType)
    hasVPIPInRange(pName, pType;)   // sve tri statistike moraju biti
    hasPFRInRange(pName, pType;)    // u opsegu ISTOG profila
    hasAFInRange(pName, pType;)
    hasEnoughHands(pName;)          // ≥ 30 ruku
end
```

Pravilo `Classify opponent profile` poziva `isPlayerType($name, $type;)` sa **`$type`
neuvezanim** — engine enumeriše profile (preko `ProfileRange`) i traži onaj kod kog sve
statistike upadaju u opseg. Pouzdanost se računa iz broja ruku (≥300 HIGH, ≥100 MEDIUM,
inače LOW) i umeće se `OpponentProfile`.

Opsezi po profilu:

| Profil | VPIP | PFR | AF |
|---|---|---|---|
| TAG | 15–22 | 12–20 | 2.0–3.5 |
| LAG | 25–100 | 20–100 | 3.0–100 |
| NIT | 0–12 | 0–9 | 0–100 |
| CALLING_STATION | 25–100 | 0–10 | 0–1.5 |
| MANIAC | 35–100 | 25–100 | 3.5–100 |

### 6.4. CEP — obrasci u realnom vremenu

`realtime.drl` radi u `cepKB` (stream mode, pseudo clock). Događaji su deklarisani sa
`@role(event)` i `@timestamp(ts)`.

| Pravilo | Logika | Izlaz |
|---|---|---|
| `Detect own tilt after big loss` | gubitak pota >50, pa ≥3 atipične akcije u narednih 15 min (`this after[0s,15m]`) | `TiltAlert` |
| `Detect heater` | ≥3 dobitka >50 u prozoru 30 min (`window:time(30m)`) | `HeaterAlert` |
| `Detect cooler` | ≥3 gubitka >50 u prozoru 30 min | `CoolerAlert` |
| `Detect suspicious bot-like behavior` | prosek vremena odluke <1.5s u poslednjih 20 akcija (`window:length(20)`, `average`) | `SuspiciousBehaviorAlert` |
| `Detect opponent style shift` | \|VPIP_RECENT − VPIP\| ≥ 10 | `OpponentStyleShift` |
| `Detect bluff frequency anomaly` | ≥3 blefa u poslednjih 6 showdown-a (`window:length(6)`) | `BluffFrequencyAnomaly` |

---

## 7. Testovi

`mvn test` → **13 testova, svi prolaze.**

| Test klasa | Pokriva | Br. |
|---|---|---|
| `ForwardChainingTest` | primer iz specifikacije (Marko → RAISE 250) i fold scenario | 2 |
| `AccumulateTest` | 100 ruku → VPIP 20, PFR 14, 3-bet 5, AF 2.8, HANDS 100 | 1 |
| `BackwardChainingTest` | klasifikacija TAG (HIGH), NIT (MEDIUM), LAG | 3 |
| `CepTest` | tilt (i negativan slučaj), heater, cooler, bot, bluff anomaly, style shift | 7 |

Testovi grade `KieContainer` sa classpath-a, kreiraju `decisionSession` /
`cepSession`, umeću činjenice, pozivaju `fireAllRules()` i proveravaju izvedene činjenice.
`TestSupport` sadrži pomoćne metode za čitanje činjenica iz radne memorije.

### Trace primera iz specifikacije (poglavlje 5)

Ulaz: Marko `As Ks`, board `Ah 7d 2c Kc` (TURN), BUTTON, pot 100, Petar RAISE 80,
`OpponentProfile(Petar, TAG, HIGH)`.

1. **Nivo 1**: `HandStrength(Marko, TWO_PAIR_TOP_TWO)` (parovi A i K = dve najviše karte);
   `BoardTexture(SEMI_WET, flushDrawPossible)` (dve tref karte); `PotOdds ≈ 0.31`
   (80 / (100 + 160)); `StackToPotRatio(Marko, 15)`.
2. **Nivo 2**: top two pair + BUTTON + SEMI_WET + TAG → `SituationCategory(Marko, STRONG_VALUE_SPOT)`.
3. **Nivo 3**: `RaiseForValueOnStrongSpot` → `Recommendation(RAISE, 250, ...)` (2.5 × pot).

---

## 8. Pokretanje

```bash
mvn spring-boot:run
```

Testovi:

```bash
mvn test
```

Zahtevi: JDK 17+ (testirano na JDK 24), internet za prvi build (povlači Spring Boot i Drools 10.2.0).
U `pom.xml` je `--add-opens` u surefire konfiguraciji zbog stroge enkapsulacije na novom JDK.

---

## 9. Mapiranje funkcionalnih zahteva → implementacija

| # | Funkcionalni zahtev (spec.) | Gde je realizovano |
|---|---|---|
| 1 | Unos trenutne ruke | `POST /api/advisor/recommendation` |
| 3 | Evaluacija jačine ruke | `HandEvaluator` + `EvaluateHandStrength` |
| 4 | Klasifikacija teksture boarda | `BoardTextureClassifier` + `ClassifyBoardTexture` |
| 5 | Pot odds, SPR | `ComputePotOdds`, `ComputeStackToPotRatio` |
| 6 | Preporuka akcije i veličina | Forward nivo 3 (`Recommendation`) |
| 7 | Tekstualno obrazloženje | `Recommendation.explanation` |
| 8 | Statistike protivnika | `accumulate/opponent-stats.drl` |
| 9 | Klasifikacija profila (backward) | `backwardchaining/player-profile.drl` |
| 10 | Tilt i promena stila (CEP) | `Detect own tilt...`, `Detect opponent style shift` |
| 11 | Bot-like ponašanje (vreme odluke) | `Detect suspicious bot-like behavior` |

Zahtev 2 (import hand history fajlova), 12 (korisnički template-i) i 13 (izveštaji)
nisu implementirani u ovoj verziji. PostgreSQL i Angular/React frontend takođe nisu dodati.

---

## 10. Odstupanja od specifikacije (svesna pojednostavljenja)

- **Accumulate bez sliding window-a** (objašnjeno u 6.2).
- **Forward i CEP koriste odvojene KIE baze** (cloud vs stream). U specifikaciji su
  prikazani zajedno; razdvajanje je praktično jer CEP zahteva stream mod i clock.
- **Nema PostgreSQL perzistencije i Angular/React frontenda**; aplikativni deo je
  implementiran kao Spring Boot REST API.
- **Nema importera hand history fajlova, korisničkih template pravila i izveštaja**.
- Poker evaluacija pokriva standardne kategorije; egzotični rubni slučajevi (npr. wheel
  straight kao deo open-ended draw-a) tretiraju se pojednostavljeno.
- Profili imaju delom preklapajuće opsege (npr. LAG i MANIAC u ekstremu); za jednoznačnu
  klasifikaciju koriste se ulazi koji upadaju u tačno jedan profil.
