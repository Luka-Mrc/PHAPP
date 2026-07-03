import type {
  ActionRequest,
  AdviceRequest,
  AlertRequest,
  PlayedHandRequest,
  PlayerActionEventRequest,
  ProfileRequest,
  ShowdownEventRequest
} from './types';

// =====================================================================
//  HAND ADVISOR primeri - svaki gadja jedno od 6 pravila preporuke
//  (RAISE value, BET value na suvom, RAISE semi-bluff, CALL bluff-catch,
//   CHECK trap, FOLD).
// =====================================================================

// Value raise na semi-wet board-u -> RAISE ~2.5x pot (primer iz specifikacije).
export function markoAdvice(): AdviceRequest {
  return {
    hero: 'Marko',
    holeCards: ['As', 'Ks'],
    boardCards: ['Ah', '7d', '2c', 'Kc'],
    street: 'TURN',
    position: 'BUTTON',
    pot: 100,
    stack: 1500,
    activePlayers: 2,
    actions: [
      {
        player: 'Petar',
        type: 'RAISE',
        size: 80,
        street: 'TURN',
        voluntary: true,
        potBefore: 100
      }
    ],
    opponentProfiles: [{ player: 'Petar', type: 'TAG', confidence: 'HIGH' }],
    playerStats: [],
    playedHands: [],
    bluffAnomalyPlayers: []
  };
}

// Slaba ruka bez draw-a protiv agresije tight protivnika -> FOLD.
export function weakAdvice(): AdviceRequest {
  return {
    hero: 'Hero',
    holeCards: ['2h', '8s'],
    boardCards: ['Ah', 'Kd', 'Qc'],
    street: 'FLOP',
    position: 'EARLY',
    pot: 60,
    stack: 1000,
    activePlayers: 2,
    actions: [{ player: 'Villain', type: 'RAISE', size: 45, street: 'FLOP', voluntary: true, potBefore: 60 }],
    opponentProfiles: [{ player: 'Villain', type: 'TAG', confidence: 'HIGH' }],
    playerStats: [],
    playedHands: [],
    bluffAnomalyPlayers: []
  };
}

// Jaka made ruka (TWO_PAIR_TOP_TWO) na suvom board-u -> mali value BET (~0.33x pot).
export function dryValueAdvice(): AdviceRequest {
  return {
    hero: 'Hero',
    holeCards: ['Ks', '8h'],
    boardCards: ['Kd', '8c', '3h'],
    street: 'FLOP',
    position: 'BUTTON',
    pot: 100,
    stack: 1000,
    activePlayers: 2,
    actions: [],
    opponentProfiles: [{ player: 'Villain', type: 'TAG', confidence: 'HIGH' }],
    playerStats: [],
    playedHands: [],
    bluffAnomalyPlayers: []
  };
}

// Jak flush draw u poziciji, dubok stack, heads-up -> RAISE kao semi-bluff (~2x pot).
export function semiBluffAdvice(): AdviceRequest {
  return {
    hero: 'Hero',
    holeCards: ['Ah', 'Qh'],
    boardCards: ['7h', '2h', 'Kc'],
    street: 'FLOP',
    position: 'BUTTON',
    pot: 100,
    stack: 1200,
    activePlayers: 2,
    actions: [{ player: 'Villain', type: 'BET', size: 40, street: 'FLOP', voluntary: true, potBefore: 100 }],
    opponentProfiles: [{ player: 'Villain', type: 'LAG', confidence: 'MEDIUM' }],
    playerStats: [],
    playedHands: [],
    bluffAnomalyPlayers: []
  };
}

// Marginalna ruka (PAIR) protiv protivnika sa anomalijom blefa -> CALL (bluff catch).
export function bluffCatchAdvice(): AdviceRequest {
  return {
    hero: 'Hero',
    holeCards: ['Ah', 'Kc'],
    boardCards: ['As', '9d', '4h'],
    street: 'FLOP',
    position: 'LATE',
    pot: 150,
    stack: 900,
    activePlayers: 2,
    actions: [{ player: 'Villain', type: 'BET', size: 90, street: 'FLOP', voluntary: true, potBefore: 150 }],
    opponentProfiles: [{ player: 'Villain', type: 'MANIAC', confidence: 'HIGH' }],
    playerStats: [],
    playedHands: [],
    bluffAnomalyPlayers: ['Villain']
  };
}

// Nut ruka (FULL_HOUSE) na suvom board-u -> CHECK (trap).
export function trapAdvice(): AdviceRequest {
  return {
    hero: 'Hero',
    holeCards: ['Kh', 'Kc'],
    boardCards: ['9c', '9d', 'Ks'],
    street: 'FLOP',
    position: 'BUTTON',
    pot: 120,
    stack: 1000,
    activePlayers: 2,
    actions: [{ player: 'Villain', type: 'BET', size: 60, street: 'FLOP', voluntary: true, potBefore: 120 }],
    opponentProfiles: [{ player: 'Villain', type: 'CALLING_STATION', confidence: 'MEDIUM' }],
    playerStats: [],
    playedHands: [],
    bluffAnomalyPlayers: []
  };
}

// =====================================================================
//  PROFILER primeri - istorija od 100 ruku + akcije, iz kojih accumulate
//  racuna VPIP/PFR/AF, a backward chaining dokazuje tip profila.
// =====================================================================

type ProfileShape = {
  vpip: number;
  pfr: number;
  threeBet: number;
  facedThreeBet: number;
  foldToThreeBet: number;
  cbetOpp: number;
  cbet: number;
  wtsd: number;
  raises: number;
  calls: number;
};

// Gradi 100 ruku gde je "koliko" prvih ruku oznaceno za svaku osobinu,
// pa je procenat jednak broju (VPIP = vpip%, PFR = pfr%). AF = raises/calls.
function buildProfileHistory(player: string, shape: ProfileShape): ProfileRequest {
  const playedHands: PlayedHandRequest[] = [];
  for (let i = 0; i < 100; i += 1) {
    playedHands.push({
      player,
      voluntaryPutIn: i < shape.vpip,
      preflopRaise: i < shape.pfr,
      threeBet: i < shape.threeBet,
      facedThreeBet: i < shape.facedThreeBet,
      foldedToThreeBet: i < shape.foldToThreeBet,
      continuationBetOpportunity: i < shape.cbetOpp,
      continuationBet: i < shape.cbet,
      wentToShowdown: i < shape.wtsd
    });
  }
  const actions: ActionRequest[] = [
    ...Array.from({ length: shape.raises }, () => ({
      player,
      type: 'RAISE' as const,
      size: 10,
      street: 'PREFLOP' as const,
      voluntary: true,
      potBefore: 40
    })),
    ...Array.from({ length: shape.calls }, () => ({
      player,
      type: 'CALL' as const,
      size: 10,
      street: 'PREFLOP' as const,
      voluntary: true,
      potBefore: 40
    }))
  ];
  return { player, playedHands, actions, playerStats: [] };
}

// TAG: tight-aggressive. VPIP 20, PFR 14, AF 2.8.
export function profileDemo(): ProfileRequest {
  return buildProfileHistory('Villain', {
    vpip: 20, pfr: 14, threeBet: 5, facedThreeBet: 12, foldToThreeBet: 6,
    cbetOpp: 18, cbet: 11, wtsd: 24, raises: 28, calls: 10
  });
}

// LAG: loose-aggressive. VPIP 30, PFR 24, AF 3.3.
export function lagProfile(): ProfileRequest {
  return buildProfileHistory('Milan', {
    vpip: 30, pfr: 24, threeBet: 8, facedThreeBet: 15, foldToThreeBet: 5,
    cbetOpp: 26, cbet: 19, wtsd: 28, raises: 33, calls: 10
  });
}

// NIT: veoma tight i pasivan. VPIP 9, PFR 6, AF 0.75.
export function nitProfile(): ProfileRequest {
  return buildProfileHistory('Mika', {
    vpip: 9, pfr: 6, threeBet: 2, facedThreeBet: 10, foldToThreeBet: 8,
    cbetOpp: 7, cbet: 5, wtsd: 12, raises: 6, calls: 8
  });
}

// CALLING_STATION: loose-passive. VPIP 40, PFR 6, AF 0.17.
export function callingStationProfile(): ProfileRequest {
  return buildProfileHistory('Boss', {
    vpip: 40, pfr: 6, threeBet: 1, facedThreeBet: 20, foldToThreeBet: 2,
    cbetOpp: 15, cbet: 4, wtsd: 35, raises: 5, calls: 30
  });
}

// MANIAC: ekstremno agresivan. VPIP 55, PFR 42, AF 6.25.
export function maniacProfile(): ProfileRequest {
  return buildProfileHistory('Luka', {
    vpip: 55, pfr: 42, threeBet: 18, facedThreeBet: 20, foldToThreeBet: 2,
    cbetOpp: 40, cbet: 34, wtsd: 38, raises: 50, calls: 8
  });
}

// =====================================================================
//  REAL-TIME ALERTS primeri (CEP). Timestampovi su u milisekundama i svi
//  su unutar ~10 min, sto je bitno jer se vremenska pravila (window:time)
//  proveravaju u odnosu na poslednji dogadjaj.
// =====================================================================

const MIN = 60_000;

// Prosti primeri (po jedan obrazac).
export function heaterAlerts(): AlertRequest {
  return {
    wins: [0, 5, 10].map((minute) => ({ player: 'self', amount: 120, timestamp: minute * MIN })),
    losses: [],
    actions: [],
    showdowns: [],
    playerStats: []
  };
}

export function tiltAlerts(): AlertRequest {
  const actions: PlayerActionEventRequest[] = [3, 6, 9].map((minute) => ({
    player: 'self',
    type: 'RAISE',
    size: 100,
    atypicalForPlayer: true,
    decisionMillis: 2000,
    timestamp: minute * MIN
  }));
  return {
    wins: [],
    losses: [{ player: 'self', amount: 200, timestamp: 0 }],
    actions,
    showdowns: [],
    playerStats: []
  };
}

export function botAlerts(): AlertRequest {
  return {
    wins: [],
    losses: [],
    actions: Array.from({ length: 20 }, (_, i) => ({
      player: 'bot',
      type: 'CALL' as const,
      size: 10,
      atypicalForPlayer: false,
      decisionMillis: 1000,
      timestamp: i * 10_000
    })),
    showdowns: [],
    playerStats: []
  };
}

export function styleShiftAlerts(): AlertRequest {
  return {
    wins: [],
    losses: [],
    actions: [],
    showdowns: [],
    playerStats: [
      { player: 'villain', name: 'VPIP', value: 20 },
      { player: 'villain', name: 'VPIP_RECENT', value: 35 }
    ]
  };
}

// Kompletan sto: jedan Run koji pali 5 razlicitih alerta iz bogate istorije.
//  self  -> COOLER (3 velika gubitka) + TILT (gubitak pa 3 atipicne akcije)
//  Ivan  -> SUSPICIOUS bot (20 brzih odluka < 1.5s)
//  Goran -> STYLE_SHIFT (VPIP skok) + BLUFF_FREQUENCY_ANOMALY (4 blefa)
export function fullReadAlerts(): AlertRequest {
  const botActions: PlayerActionEventRequest[] = Array.from({ length: 20 }, (_, i) => ({
    player: 'Ivan',
    type: 'CALL' as const,
    size: 15,
    atypicalForPlayer: false,
    decisionMillis: 800,
    timestamp: 7 * MIN + i * 9_000
  }));
  const tiltActions: PlayerActionEventRequest[] = [1, 3, 6].map((minute) => ({
    player: 'self',
    type: 'RAISE' as const,
    size: 150,
    atypicalForPlayer: true,
    decisionMillis: 2500,
    timestamp: minute * MIN
  }));
  const showdowns: ShowdownEventRequest[] = [
    { player: 'Goran', bluff: true, timestamp: 8 * MIN },
    { player: 'Goran', bluff: false, timestamp: 8 * MIN + 10_000 },
    { player: 'Goran', bluff: true, timestamp: 8 * MIN + 20_000 },
    { player: 'Goran', bluff: true, timestamp: 8 * MIN + 30_000 },
    { player: 'Goran', bluff: false, timestamp: 8 * MIN + 40_000 },
    { player: 'Goran', bluff: true, timestamp: 8 * MIN + 50_000 }
  ];
  return {
    wins: [],
    losses: [
      { player: 'self', amount: 200, timestamp: 0 },
      { player: 'self', amount: 120, timestamp: 2 * MIN },
      { player: 'self', amount: 90, timestamp: 5 * MIN }
    ],
    actions: [...tiltActions, ...botActions],
    showdowns,
    playerStats: [
      { player: 'Goran', name: 'VPIP', value: 18 },
      { player: 'Goran', name: 'VPIP_RECENT', value: 34 }
    ]
  };
}

// Ja sam na heater-u dok je jedan protivnik i sumnjivo brz i cesto blefira.
//  self  -> HEATER (3 velika dobitka)
//  Nikola-> SUSPICIOUS bot + BLUFF_FREQUENCY_ANOMALY
export function heaterBotAlerts(): AlertRequest {
  const botActions: PlayerActionEventRequest[] = Array.from({ length: 20 }, (_, i) => ({
    player: 'Nikola',
    type: 'RAISE' as const,
    size: 30,
    atypicalForPlayer: false,
    decisionMillis: 700,
    timestamp: i * 5_000
  }));
  const showdowns: ShowdownEventRequest[] = [1, 2, 3].map((n) => ({
    player: 'Nikola',
    bluff: true,
    timestamp: 2 * MIN + n * 10_000
  }));
  return {
    wins: [0, 5, 10].map((minute) => ({ player: 'self', amount: 180, timestamp: minute * MIN })),
    losses: [],
    actions: botActions,
    showdowns,
    playerStats: []
  };
}
