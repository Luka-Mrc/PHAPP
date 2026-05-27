# Poker Hand Advisor & Player Profiler — Drools baza znanja

Drools/KIE baza znanja za savetovanje poker odluka i profilisanje protivnika
(predmet *Sistemi bazirani na znanju*). Ovaj modul sadrži **domenski model, `.drl`
pravila i JUnit testove** — bez Spring Boot-a, REST-a i baze.

## Pokretanje

```bash
mvn test
```

Zahteva JDK 17+ (testirano na JDK 24). Drools verzija: 10.2.0.

## Struktura

```
src/main/java/rs/ftn/sbz/poker/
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

## Reprodukcija primera iz specifikacije

`ForwardChainingTest.markoExampleProducesRaiseForValue` rekonstruise primer iz
poglavlja 5: Marko (As Ks) na board-u Ah 7d 2c Kc, button, pot 100, Petar (TAG)
raise 80 → sistem zakljucuje `TWO_PAIR_TOP_TWO`, `SEMI_WET`, pot odds ~31%,
`STRONG_VALUE_SPOT` i preporuku **RAISE 250**.

## Napomene

- Poker evaluacija (jacina ruke, draw-ovi, tekstura) je u Java util klasama da bi
  pravila ostala citljiva; pravila pozivaju te funkcije i ubacuju izvedene cinjenice.
- Accumulate statistike su implementirane bez `window:length` (cloud mode) — racunaju
  se nad svim cinjenicama u radnoj memoriji. Varijanta sa sliding window-om iz
  specifikacije zahteva stream mode i `@role(event)` na istorijskim cinjenicama.
```
