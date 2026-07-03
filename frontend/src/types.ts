export type Street = 'PREFLOP' | 'FLOP' | 'TURN' | 'RIVER';
export type PositionType = 'EARLY' | 'MIDDLE' | 'LATE' | 'BUTTON' | 'BLINDS';
export type ActionType = 'FOLD' | 'CHECK' | 'CALL' | 'BET' | 'RAISE';
export type ProfileType = 'TAG' | 'LAG' | 'NIT' | 'CALLING_STATION' | 'MANIAC' | 'UNKNOWN';
export type Confidence = 'LOW' | 'MEDIUM' | 'HIGH';
export type RunType = 'ADVICE' | 'PROFILE' | 'ALERT';
export type TemplateType = 'VALUE_RAISE_MULTIPLIER' | 'DRY_VALUE_BET_FRACTION' | 'SEMI_BLUFF_RAISE_MULTIPLIER';

export type ActionRequest = {
  player: string;
  type: ActionType;
  size: number;
  street: Street;
  voluntary: boolean;
  potBefore: number;
};

export type OpponentProfileRequest = {
  player: string;
  type: ProfileType;
  confidence: Confidence;
};

export type PlayerStatRequest = {
  player: string;
  name: string;
  value: number;
};

export type PlayedHandRequest = {
  player: string;
  voluntaryPutIn: boolean;
  preflopRaise: boolean;
  threeBet: boolean;
  facedThreeBet: boolean;
  foldedToThreeBet: boolean;
  continuationBetOpportunity: boolean;
  continuationBet: boolean;
  wentToShowdown: boolean;
};

export type AdviceRequest = {
  hero: string;
  holeCards: string[];
  boardCards: string[];
  street: Street;
  position: PositionType;
  pot: number;
  stack: number;
  activePlayers: number;
  actions: ActionRequest[];
  opponentProfiles: OpponentProfileRequest[];
  playerStats: PlayerStatRequest[];
  playedHands: PlayedHandRequest[];
  bluffAnomalyPlayers: string[];
};

export type ProfileRequest = {
  player: string;
  playedHands: PlayedHandRequest[];
  actions: ActionRequest[];
  playerStats: PlayerStatRequest[];
};

export type PotEventRequest = {
  player: string;
  amount: number;
  timestamp: number;
};

export type PlayerActionEventRequest = {
  player: string;
  type: ActionType;
  size: number;
  atypicalForPlayer: boolean;
  decisionMillis: number;
  timestamp: number;
};

export type ShowdownEventRequest = {
  player: string;
  bluff: boolean;
  timestamp: number;
};

export type AlertRequest = {
  wins: PotEventRequest[];
  losses: PotEventRequest[];
  actions: PlayerActionEventRequest[];
  showdowns: ShowdownEventRequest[];
  playerStats: PlayerStatRequest[];
};

export type Recommendation = {
  player: string;
  action: ActionType;
  size: number;
  explanation: string;
};

export type AdviceResponse = {
  recommendation?: Recommendation | null;
  handStrength?: { player: string; category: string } | null;
  draws?: Array<{ player: string; type: string }>;
  boardTexture?: {
    type: string;
    flushDrawPossible: boolean;
    paired: boolean;
    monotone: boolean;
    twoTone: boolean;
    connected: boolean;
  } | null;
  potOdds?: { requiredEquity: number; requiredEquityPercent: number } | null;
  stackToPotRatio?: { player: string; spr: number } | null;
  situation?: { player: string; type: string } | null;
  opponentProfiles?: Array<{ player: string; type: ProfileType; confidence: Confidence }>;
  playerStats?: Record<string, number>;
};

export type ProfileResponse = {
  profile?: { player: string; type: ProfileType; confidence: Confidence } | null;
  playerStats?: Record<string, number>;
};

export type AlertResponse = {
  tiltAlerts: AlertMessage[];
  heaterAlerts: AlertMessage[];
  coolerAlerts: AlertMessage[];
  suspiciousBehaviorAlerts: AlertMessage[];
  opponentStyleShifts: AlertMessage[];
  bluffFrequencyAnomalies: Array<{ player: string }>;
};

export type AlertMessage = {
  player: string;
  message: string;
};

export type SessionResponse = {
  id: string;
  name: string;
  description?: string | null;
  createdAt: string;
  updatedAt: string;
};

export type AppliedTemplate = {
  id: string;
  name: string;
  type: TemplateType;
  value: number;
  effect: string;
};

export type AppRunResponse<TResponse = AdviceResponse | ProfileResponse | AlertResponse> = {
  id: string;
  sessionId: string;
  type: RunType;
  label?: string | null;
  createdAt: string;
  request: unknown;
  response: TResponse;
  appliedTemplates: AppliedTemplate[];
};

export type StrategyTemplate = {
  id: string;
  name: string;
  type: TemplateType;
  enabled: boolean;
  value: number;
  priority: number;
  description?: string | null;
  createdAt: string;
  updatedAt: string;
};

export type ReportSummary = {
  sessionId?: string | null;
  totalRuns: number;
  adviceRuns: number;
  profileRuns: number;
  alertRuns: number;
  lastRunAt?: string | null;
  recommendations: Record<string, number>;
  alerts: Record<string, number>;
  players: string[];
};

export const streets: Street[] = ['PREFLOP', 'FLOP', 'TURN', 'RIVER'];
export const positions: PositionType[] = ['EARLY', 'MIDDLE', 'LATE', 'BUTTON', 'BLINDS'];
export const actions: ActionType[] = ['FOLD', 'CHECK', 'CALL', 'BET', 'RAISE'];
export const profiles: ProfileType[] = ['TAG', 'LAG', 'NIT', 'CALLING_STATION', 'MANIAC', 'UNKNOWN'];
export const confidences: Confidence[] = ['LOW', 'MEDIUM', 'HIGH'];
export const templateTypes: TemplateType[] = [
  'VALUE_RAISE_MULTIPLIER',
  'DRY_VALUE_BET_FRACTION',
  'SEMI_BLUFF_RAISE_MULTIPLIER'
];
