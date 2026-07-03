import type {
  ActionRequest,
  AdviceRequest,
  AlertRequest,
  PlayedHandRequest,
  PlayerActionEventRequest,
  ProfileRequest
} from './types';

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

export function profileDemo(): ProfileRequest {
  const playedHands: PlayedHandRequest[] = [];
  for (let i = 0; i < 100; i += 1) {
    playedHands.push({
      player: 'Villain',
      voluntaryPutIn: i < 20,
      preflopRaise: i < 14,
      threeBet: i < 5,
      facedThreeBet: i < 12,
      foldedToThreeBet: i < 6,
      continuationBetOpportunity: i < 18,
      continuationBet: i < 11,
      wentToShowdown: i < 24
    });
  }
  const actions: ActionRequest[] = [
    ...Array.from({ length: 28 }, () => ({ player: 'Villain', type: 'RAISE' as const, size: 10, street: 'PREFLOP' as const, voluntary: true, potBefore: 40 })),
    ...Array.from({ length: 10 }, () => ({ player: 'Villain', type: 'CALL' as const, size: 10, street: 'PREFLOP' as const, voluntary: true, potBefore: 40 }))
  ];
  return { player: 'Villain', playedHands, actions, playerStats: [] };
}

export function heaterAlerts(): AlertRequest {
  return {
    wins: [0, 5, 10].map((minute) => ({ player: 'self', amount: 120, timestamp: minute * 60_000 })),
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
    timestamp: minute * 60_000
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
