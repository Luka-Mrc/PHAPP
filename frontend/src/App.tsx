import { useEffect, useMemo, useState } from 'react';
import { NavLink, Route, Routes } from 'react-router-dom';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import {
  Activity,
  AlertTriangle,
  BarChart3,
  Bot,
  Brain,
  CheckCircle2,
  Clock3,
  Database,
  FileJson,
  History,
  Layers3,
  Play,
  Plus,
  Save,
  Settings2,
  Trash2,
  UserRound
} from 'lucide-react';
import { api } from './api';
import {
  bluffCatchAdvice,
  botAlerts,
  callingStationProfile,
  dryValueAdvice,
  fullReadAlerts,
  heaterAlerts,
  heaterBotAlerts,
  lagProfile,
  maniacProfile,
  markoAdvice,
  nitProfile,
  profileDemo,
  semiBluffAdvice,
  styleShiftAlerts,
  tiltAlerts,
  trapAdvice,
  weakAdvice
} from './demo';
import type {
  ActionRequest,
  AdviceRequest,
  AdviceResponse,
  AlertRequest,
  AlertResponse,
  AppRunResponse,
  PlayedHandRequest,
  PlayerActionEventRequest,
  PlayerStatRequest,
  ProfileType,
  PotEventRequest,
  ProfileRequest,
  ProfileResponse,
  RunType,
  SessionResponse,
  ShowdownEventRequest,
  StrategyTemplate
} from './types';
import {
  actions,
  confidences,
  positions,
  profiles,
  streets,
  templateTypes
} from './types';

const ranks = ['A', 'K', 'Q', 'J', 'T', '9', '8', '7', '6', '5', '4', '3', '2'];
const suits = [
  { id: 's', label: 'S' },
  { id: 'h', label: 'H' },
  { id: 'd', label: 'D' },
  { id: 'c', label: 'C' }
];
const allCards = suits.flatMap((suit) => ranks.map((rank) => `${rank}${suit.id}`));

// 7 legendarnih poker igraca, sa profilom koji odgovara njihovom poznatom
// stilu igre. Koristi se za auto-fill imena kada se dodaje protivnik u Hand
// Advisoru. Izvori: PokerNews, WSOP.com, Wikipedia.
type PokerLegend = { name: string; type: ProfileType };

const pokerLegends: PokerLegend[] = [
  { name: 'Doyle Brunson', type: 'LAG' },
  { name: 'Phil Ivey', type: 'LAG' },
  { name: 'Phil Hellmuth', type: 'TAG' },
  { name: 'Daniel Negreanu', type: 'TAG' },
  { name: 'Stu Ungar', type: 'MANIAC' },
  { name: 'Johnny Chan', type: 'TAG' },
  { name: 'Erik Seidel', type: 'TAG' }
];

function nextLegend(rows: { player: string }[]): PokerLegend {
  const used = new Set(rows.map((row) => row.player));
  return pokerLegends.find((legend) => !used.has(legend.name))
    ?? pokerLegends[rows.length % pokerLegends.length];
}

const tablePositions = ['BTN', 'SB', 'BB', 'UTG', 'UTG+1', 'LJ', 'HJ', 'CO'] as const;

type TablePosition = typeof tablePositions[number];

type TablePlayer = {
  id: string;
  position: TablePosition;
  name: string;
  stack: number;
  profile: ProfileType;
  cards?: string[];
  action?: string;
  status?: string;
  active?: boolean;
};

const initialTablePlayers: TablePlayer[] = [
  { id: 'hero', position: 'BTN', name: 'Hero', stack: 101000, profile: 'UNKNOWN', cards: ['Ah', 'Kh'], status: 'WIN', action: 'Raise', active: true },
  { id: 'boss', position: 'SB', name: 'Boss lang', stack: 23010, profile: 'CALLING_STATION', action: 'Fold' },
  { id: 'mark', position: 'BB', name: 'Mark92', stack: 10168, profile: 'NIT', action: 'Check' },
  { id: 'petar', position: 'UTG', name: 'Petar', stack: 16420, profile: 'TAG', cards: ['Kd', 'Ks'], action: 'Call', active: true },
  { id: 'milan', position: 'UTG+1', name: 'Milan', stack: 17000, profile: 'LAG', action: 'Fold' },
  { id: 'rapp', position: 'LJ', name: 'rappdo11', stack: 8000, profile: 'UNKNOWN', action: 'Call' },
  { id: 'ana', position: 'HJ', name: 'Ana', stack: 19300, profile: 'UNKNOWN', action: 'Fold' },
  { id: 'luka', position: 'CO', name: 'Luka', stack: 14900, profile: 'MANIAC', action: 'Bet' }
];

function App() {
  const queryClient = useQueryClient();
  const [sessionId, setSessionId] = useState<string>('');
  const [tablePlayers, setTablePlayers] = useState<TablePlayer[]>(initialTablePlayers);
  const [adviceRequest, setAdviceRequest] = useState<AdviceRequest>(markoAdvice());
  const sessions = useQuery({ queryKey: ['sessions'], queryFn: api.sessions });
  const health = useQuery({ queryKey: ['health'], queryFn: api.health, refetchInterval: 10_000 });
  const createSession = useMutation({
    mutationFn: api.createSession,
    onSuccess: (session) => {
      setSessionId(session.id);
      queryClient.invalidateQueries({ queryKey: ['sessions'] });
    }
  });

  useEffect(() => {
    if (sessions.data && sessions.data.length > 0 && !sessionId) {
      setSessionId(sessions.data[0].id);
    }
    if (sessions.data && sessions.data.length === 0 && !createSession.isPending && !createSession.isSuccess) {
      createSession.mutate({ name: 'Demo sesija', description: 'Lokalna v1 sesija' });
    }
  }, [sessions.data, sessionId, createSession]);

  const currentSession = sessions.data?.find((session) => session.id === sessionId);

  return (
    <div className="shell">
      <aside className="sidebar">
        <div className="brand">
          <div className="brand-mark">PA</div>
          <div>
            <strong>Poker Advisor</strong>
            <span>Drools v1</span>
          </div>
        </div>
        <nav className="nav">
          <NavItem to="/" icon={<Brain size={18} />} label="Hand Advisor" />
          <NavItem to="/visualizer" icon={<Layers3 size={18} />} label="Visualizer" />
          <NavItem to="/profile" icon={<UserRound size={18} />} label="Profiler" />
          <NavItem to="/alerts" icon={<AlertTriangle size={18} />} label="Alerts" />
          <NavItem to="/history" icon={<History size={18} />} label="History" />
          <NavItem to="/templates" icon={<Settings2 size={18} />} label="Templates" />
          <NavItem to="/reports" icon={<BarChart3 size={18} />} label="Reports" />
        </nav>
      </aside>

      <main className="main">
        <header className="topbar">
          <div className="session-control">
            <Database size={18} />
            <select value={sessionId} onChange={(event) => setSessionId(event.target.value)}>
              {(sessions.data ?? []).map((session) => (
                <option key={session.id} value={session.id}>
                  {session.name}
                </option>
              ))}
            </select>
            <button
              className="icon-button"
              type="button"
              title="Nova sesija"
              onClick={() => createSession.mutate({ name: `Sesija ${new Date().toLocaleTimeString()}` })}
            >
              <Plus size={17} />
            </button>
          </div>
          <div className={`health ${health.data?.status === 'ok' ? 'ok' : 'down'}`}>
            {health.data?.status === 'ok' ? <CheckCircle2 size={16} /> : <Activity size={16} />}
            <span>{health.data?.status === 'ok' ? 'Backend OK' : 'Backend offline'}</span>
          </div>
        </header>

        <Routes>
          <Route path="/" element={<HandAdvisor session={currentSession} request={adviceRequest} setRequest={setAdviceRequest} />} />
          <Route path="/visualizer" element={<TableVisualizer request={adviceRequest} />} />
          <Route path="/profile" element={
            <OpponentProfiler
              session={currentSession}
              tablePlayers={tablePlayers}
              onTablePlayersChange={setTablePlayers}
            />
          } />
          <Route path="/alerts" element={<RealtimeAlerts session={currentSession} />} />
          <Route path="/history" element={<HistoryView session={currentSession} />} />
          <Route path="/templates" element={<TemplatesView />} />
          <Route path="/reports" element={<ReportsView session={currentSession} />} />
        </Routes>
      </main>
    </div>
  );
}

function NavItem({ to, icon, label }: { to: string; icon: React.ReactNode; label: string }) {
  return (
    <NavLink to={to} end={to === '/'} className={({ isActive }) => `nav-item ${isActive ? 'active' : ''}`}>
      {icon}
      <span>{label}</span>
    </NavLink>
  );
}

function HandAdvisor({ session, request, setRequest }: {
  session?: SessionResponse;
  request: AdviceRequest;
  setRequest: React.Dispatch<React.SetStateAction<AdviceRequest>>;
}) {
  const queryClient = useQueryClient();
  const [result, setResult] = useState<AppRunResponse<AdviceResponse> | null>(null);
  const mutation = useMutation({
    mutationFn: () => api.runAdvice(session!.id, `${request.hero} ${request.street}`, request),
    onSuccess: (run) => {
      setResult(run);
      invalidateSessionData(queryClient, session?.id);
    }
  });

  useEffect(() => {
    setRequest((current) => ({ ...current, boardCards: current.boardCards.slice(0, boardLimit(current.street)) }));
  }, [request.street]);

  const usedByBoard = new Set(request.boardCards);
  const usedByHole = new Set(request.holeCards);

  return (
    <section className="workspace">
      <div className="workspace-grid two">
        <div className="panel">
          <PanelTitle icon={<Brain size={18} />} title="Hand Advisor" />
          <div className="form-grid">
            <Field label="Hero">
              <input value={request.hero} onChange={(event) => setRequest({ ...request, hero: event.target.value })} />
            </Field>
            <Field label="Street">
              <select value={request.street} onChange={(event) => setRequest({ ...request, street: event.target.value as AdviceRequest['street'] })}>
                {streets.map((street) => <option key={street}>{street}</option>)}
              </select>
            </Field>
            <Field label="Position">
              <select value={request.position} onChange={(event) => setRequest({ ...request, position: event.target.value as AdviceRequest['position'] })}>
                {positions.map((position) => <option key={position}>{position}</option>)}
              </select>
            </Field>
            <Field label="Pot">
              <NumberInput value={request.pot} onChange={(pot) => setRequest({ ...request, pot })} />
            </Field>
            <Field label="Stack">
              <NumberInput value={request.stack} onChange={(stack) => setRequest({ ...request, stack })} />
            </Field>
            <Field label="Active players">
              <NumberInput value={request.activePlayers} onChange={(activePlayers) => setRequest({ ...request, activePlayers })} />
            </Field>
          </div>

          <div className="picker-row">
            <CardPicker
              title="Hole cards"
              max={2}
              selected={request.holeCards}
              disabled={usedByBoard}
              onChange={(holeCards) => setRequest({ ...request, holeCards })}
            />
            <CardPicker
              title={`Board (${boardLimit(request.street)})`}
              max={boardLimit(request.street)}
              selected={request.boardCards}
              disabled={usedByHole}
              onChange={(boardCards) => setRequest({ ...request, boardCards })}
            />
          </div>

          <ActionEditor rows={request.actions} onChange={(actionsRows) => setRequest({ ...request, actions: actionsRows })} />
          <OpponentProfilesEditor rows={request.opponentProfiles} onChange={(rows) => setRequest({ ...request, opponentProfiles: rows })} />

          <div className="preset-grid">
            <button type="button" onClick={() => setRequest(markoAdvice())}><Layers3 size={16} /> Value raise</button>
            <button type="button" onClick={() => setRequest(dryValueAdvice())}><Layers3 size={16} /> Value bet (dry)</button>
            <button type="button" onClick={() => setRequest(semiBluffAdvice())}><Layers3 size={16} /> Semi-bluff</button>
            <button type="button" onClick={() => setRequest(bluffCatchAdvice())}><Layers3 size={16} /> Bluff catch</button>
            <button type="button" onClick={() => setRequest(trapAdvice())}><Layers3 size={16} /> Trap</button>
            <button type="button" onClick={() => setRequest(weakAdvice())}><Layers3 size={16} /> Fold spot</button>
          </div>
          <div className="button-row end">
            <button type="button" className="primary" disabled={!session || mutation.isPending} onClick={() => mutation.mutate()}>
              <Play size={16} /> Run
            </button>
          </div>
          <ErrorLine error={mutation.error} />
        </div>

        <ResultPanel run={result} fallback="Nema rezultata za trenutnu ruku." />
      </div>
    </section>
  );
}

function OpponentProfiler({ session, tablePlayers, onTablePlayersChange }: {
  session?: SessionResponse;
  tablePlayers: TablePlayer[];
  onTablePlayersChange: (players: TablePlayer[]) => void;
}) {
  const queryClient = useQueryClient();
  const [request, setRequest] = useState<ProfileRequest>(profileDemo());
  const [result, setResult] = useState<AppRunResponse<ProfileResponse> | null>(null);
  const mutation = useMutation({
    mutationFn: () => api.runProfile(session!.id, `Profil ${request.player}`, request),
    onSuccess: (run) => {
      setResult(run);
      invalidateSessionData(queryClient, session?.id);
    }
  });

  return (
    <section className="workspace">
      <div className="workspace-grid two">
        <div className="panel">
          <PanelTitle icon={<UserRound size={18} />} title="Opponent Profiler" />
          <TablePlayersEditor
            players={tablePlayers}
            onChange={onTablePlayersChange}
            onSelect={(player) => setRequest({ ...request, player: player.name })}
          />
          <div className="form-grid compact">
            <Field label="Player">
              <input value={request.player} onChange={(event) => setRequest({ ...request, player: event.target.value })} />
            </Field>
            <Field label="Hands">
              <input value={request.playedHands.length} readOnly />
            </Field>
          </div>
          <PlayedHandsEditor rows={request.playedHands} player={request.player} onChange={(rows) => setRequest({ ...request, playedHands: rows })} />
          <ActionEditor rows={request.actions} onChange={(rows) => setRequest({ ...request, actions: rows })} />
          <StatsEditor rows={request.playerStats} onChange={(rows) => setRequest({ ...request, playerStats: rows })} />
          <div className="preset-grid">
            <button type="button" onClick={() => setRequest(profileDemo())}><UserRound size={16} /> TAG</button>
            <button type="button" onClick={() => setRequest(lagProfile())}><UserRound size={16} /> LAG</button>
            <button type="button" onClick={() => setRequest(nitProfile())}><UserRound size={16} /> NIT</button>
            <button type="button" onClick={() => setRequest(callingStationProfile())}><UserRound size={16} /> Calling station</button>
            <button type="button" onClick={() => setRequest(maniacProfile())}><UserRound size={16} /> Maniac</button>
          </div>
          <div className="button-row end">
            <button type="button" className="primary" disabled={!session || mutation.isPending} onClick={() => mutation.mutate()}>
              <Play size={16} /> Run
            </button>
          </div>
          <ErrorLine error={mutation.error} />
        </div>
        <ProfileResult run={result} />
      </div>
    </section>
  );
}

function RealtimeAlerts({ session }: { session?: SessionResponse }) {
  const queryClient = useQueryClient();
  const [request, setRequest] = useState<AlertRequest>(heaterAlerts());
  const [result, setResult] = useState<AppRunResponse<AlertResponse> | null>(null);
  const mutation = useMutation({
    mutationFn: () => api.runAlerts(session!.id, 'CEP alerts', request),
    onSuccess: (run) => {
      setResult(run);
      invalidateSessionData(queryClient, session?.id);
    }
  });

  return (
    <section className="workspace">
      <div className="workspace-grid two">
        <div className="panel">
          <PanelTitle icon={<AlertTriangle size={18} />} title="Real-Time Alerts" />
          <div className="preset-grid">
            <button type="button" onClick={() => setRequest(heaterAlerts())}><Activity size={16} /> Heater</button>
            <button type="button" onClick={() => setRequest(tiltAlerts())}><AlertTriangle size={16} /> Tilt</button>
            <button type="button" onClick={() => setRequest(botAlerts())}><Bot size={16} /> Bot-like</button>
            <button type="button" onClick={() => setRequest(styleShiftAlerts())}><Clock3 size={16} /> Style shift</button>
            <button type="button" onClick={() => setRequest(fullReadAlerts())}><Layers3 size={16} /> Kompletan sto</button>
            <button type="button" onClick={() => setRequest(heaterBotAlerts())}><Bot size={16} /> Heater + bot</button>
          </div>
          <PotEventsEditor title="Wins" rows={request.wins} onChange={(wins) => setRequest({ ...request, wins })} />
          <PotEventsEditor title="Losses" rows={request.losses} onChange={(losses) => setRequest({ ...request, losses })} />
          <PlayerEventsEditor rows={request.actions} onChange={(rows) => setRequest({ ...request, actions: rows })} />
          <ShowdownEditor rows={request.showdowns} onChange={(rows) => setRequest({ ...request, showdowns: rows })} />
          <StatsEditor rows={request.playerStats} onChange={(rows) => setRequest({ ...request, playerStats: rows })} />
          <div className="button-row end">
            <button type="button" className="primary" disabled={!session || mutation.isPending} onClick={() => mutation.mutate()}>
              <Play size={16} /> Run
            </button>
          </div>
          <ErrorLine error={mutation.error} />
        </div>
        <AlertsResult run={result} />
      </div>
    </section>
  );
}

function HistoryView({ session }: { session?: SessionResponse }) {
  const [filter, setFilter] = useState<RunType | ''>('');
  const runs = useQuery({
    queryKey: ['runs', session?.id, filter],
    queryFn: () => api.runs(session?.id, filter || undefined, 50),
    enabled: Boolean(session)
  });
  const [selected, setSelected] = useState<AppRunResponse | null>(null);

  useEffect(() => {
    setSelected(null);
  }, [session?.id, filter]);

  return (
    <section className="workspace">
      <div className="workspace-grid two">
        <div className="panel">
          <PanelTitle icon={<History size={18} />} title="History" />
          <div className="toolbar">
            <select value={filter} onChange={(event) => setFilter(event.target.value as RunType | '')}>
              <option value="">ALL</option>
              <option value="ADVICE">ADVICE</option>
              <option value="PROFILE">PROFILE</option>
              <option value="ALERT">ALERT</option>
            </select>
          </div>
          <div className="run-list">
            {(runs.data ?? []).map((run) => (
              <button key={run.id} type="button" className={`run-row ${selected?.id === run.id ? 'selected' : ''}`} onClick={() => setSelected(run)}>
                <span className={`type-pill ${run.type.toLowerCase()}`}>{run.type}</span>
                <strong>{run.label || run.type}</strong>
                <span>{summarizeRun(run)}</span>
                <time>{formatDate(run.createdAt)}</time>
              </button>
            ))}
          </div>
        </div>
        <div className="panel">
          <PanelTitle icon={<FileJson size={18} />} title="Run details" />
          {selected ? <JsonBlock value={selected} /> : <EmptyState text="Izaberi run iz istorije." />}
        </div>
      </div>
    </section>
  );
}

function TemplatesView() {
  const queryClient = useQueryClient();
  const templates = useQuery({ queryKey: ['templates'], queryFn: api.templates });
  const [form, setForm] = useState({
    name: '3x value raise',
    type: 'VALUE_RAISE_MULTIPLIER' as const,
    value: 3,
    priority: 10,
    enabled: true,
    description: 'Value raise override'
  });
  const create = useMutation({
    mutationFn: api.createTemplate,
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ['templates'] })
  });
  const update = useMutation({
    mutationFn: ({ id, enabled }: { id: string; enabled: boolean }) => api.updateTemplate(id, { enabled }),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ['templates'] })
  });
  const remove = useMutation({
    mutationFn: api.deleteTemplate,
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ['templates'] })
  });

  return (
    <section className="workspace">
      <div className="workspace-grid two">
        <div className="panel">
          <PanelTitle icon={<Settings2 size={18} />} title="Strategy Templates" />
          <div className="form-grid">
            <Field label="Name">
              <input value={form.name} onChange={(event) => setForm({ ...form, name: event.target.value })} />
            </Field>
            <Field label="Type">
              <select value={form.type} onChange={(event) => setForm({ ...form, type: event.target.value as typeof form.type })}>
                {templateTypes.map((type) => <option key={type}>{type}</option>)}
              </select>
            </Field>
            <Field label="Value">
              <NumberInput value={form.value} step={0.1} onChange={(value) => setForm({ ...form, value })} />
            </Field>
            <Field label="Priority">
              <NumberInput value={form.priority} onChange={(priority) => setForm({ ...form, priority })} />
            </Field>
          </div>
          <Field label="Description">
            <input value={form.description} onChange={(event) => setForm({ ...form, description: event.target.value })} />
          </Field>
          <label className="check-line">
            <input type="checkbox" checked={form.enabled} onChange={(event) => setForm({ ...form, enabled: event.target.checked })} />
            Enabled
          </label>
          <div className="button-row end">
            <button type="button" className="primary" onClick={() => create.mutate(form)}>
              <Save size={16} /> Save
            </button>
          </div>
          <ErrorLine error={create.error || update.error || remove.error} />
        </div>
        <div className="panel">
          <PanelTitle icon={<Layers3 size={18} />} title="Active Rules" />
          <div className="template-list">
            {(templates.data ?? []).map((template) => (
              <TemplateRow
                key={template.id}
                template={template}
                onToggle={() => update.mutate({ id: template.id, enabled: !template.enabled })}
                onDelete={() => remove.mutate(template.id)}
              />
            ))}
          </div>
        </div>
      </div>
    </section>
  );
}

function ReportsView({ session }: { session?: SessionResponse }) {
  const report = useQuery({
    queryKey: ['report', session?.id],
    queryFn: () => api.reportSummary(session?.id),
    enabled: Boolean(session)
  });
  const data = report.data;

  return (
    <section className="workspace">
      <div className="panel">
        <PanelTitle icon={<BarChart3 size={18} />} title="Reports" />
        {data ? (
          <>
            <div className="metric-grid">
              <Metric label="Total" value={data.totalRuns} />
              <Metric label="Advice" value={data.adviceRuns} />
              <Metric label="Profiles" value={data.profileRuns} />
              <Metric label="Alerts" value={data.alertRuns} />
            </div>
            <div className="report-grid">
              <Distribution title="Recommendations" values={data.recommendations} />
              <Distribution title="Alerts" values={data.alerts} />
              <div className="subpanel">
                <h3>Players</h3>
                <div className="chip-wrap">
                  {data.players.map((player) => <span className="chip" key={player}>{player}</span>)}
                </div>
              </div>
            </div>
          </>
        ) : (
          <EmptyState text="Nema report podataka." />
        )}
      </div>
    </section>
  );
}

type VisualSeat = {
  id: string;
  name: string;
  position: string;
  profile: string;
  stack?: number;
  cards?: string[];
  action: string;
  active: boolean;
  dealer: boolean;
};

const positionTag: Record<string, string> = {
  EARLY: 'EP',
  MIDDLE: 'MP',
  LATE: 'LP',
  BUTTON: 'BTN',
  BLINDS: 'BB'
};

function lastActionLabel(request: AdviceRequest, player: string): string {
  const own = request.actions.filter((action) => action.player === player);
  if (own.length === 0) return '';
  const last = own.reduce((best, action) =>
    streets.indexOf(action.street) >= streets.indexOf(best.street) ? action : best, own[0]);
  return last.size > 0 ? `${last.type} ${formatNumber(last.size)}` : last.type;
}

function buildAdviceSeats(request: AdviceRequest): VisualSeat[] {
  const heroName = request.hero.trim() || 'Hero';
  const seats: VisualSeat[] = [{
    id: 'hero',
    name: heroName,
    position: positionTag[request.position] ?? request.position,
    profile: 'HERO',
    stack: request.stack,
    cards: request.holeCards,
    action: lastActionLabel(request, heroName),
    active: true,
    dealer: request.position === 'BUTTON'
  }];

  const seen = new Set<string>([heroName]);
  const order: string[] = [];
  for (const profile of request.opponentProfiles) {
    if (profile.player && !seen.has(profile.player)) {
      seen.add(profile.player);
      order.push(profile.player);
    }
  }
  for (const action of request.actions) {
    if (action.player && !seen.has(action.player)) {
      seen.add(action.player);
      order.push(action.player);
    }
  }

  for (const name of order) {
    const profile = request.opponentProfiles.find((row) => row.player === name)?.type ?? 'UNKNOWN';
    const action = lastActionLabel(request, name);
    seats.push({
      id: name,
      name,
      position: tablePositions[seats.length] ?? '',
      profile,
      action,
      active: action.length > 0,
      dealer: false
    });
  }
  return seats.slice(0, 8);
}

function TableVisualizer({ request }: { request: AdviceRequest }) {
  const seats = buildAdviceSeats(request);
  return (
    <section className="workspace visualizer-workspace">
      <div className="panel visualizer-panel">
        <PanelTitle icon={<Layers3 size={18} />} title="Table Visualizer" />
        <div className="visualizer-scroll">
          <div className="poker-table-stage">
            <div className="poker-table">
              <div className="table-center">
                <div className="pot-badge">Total Pot: {formatNumber(request.pot)}</div>
                <div className="board-cards">
                  {request.boardCards.length > 0
                    ? request.boardCards.map((card) => <PlayingCard key={card} card={card} />)
                    : <div className="board-empty">Preflop</div>}
                </div>
                <div className="street-badge">{request.street}</div>
              </div>
            </div>

            {seats.map((seat, index) => (
              <div className={`visual-seat seat-${index} ${seat.active ? 'active' : ''}`} key={seat.id}>
                {seat.cards && seat.cards.length > 0 ? (
                  <div className="seat-cards">
                    {seat.cards.map((card) => <PlayingCard key={card} card={card} compact />)}
                  </div>
                ) : null}
                <div className="seat-body">
                  <div className="seat-avatar">{seatInitials(seat.name)}</div>
                  <div className="seat-info">
                    <div className="seat-line">
                      <strong>{seat.name || '-'}</strong>
                      {seat.position ? <span>{seat.position}</span> : null}
                    </div>
                    <div className="seat-meta">
                      <span className="seat-profile">{seat.profile}</span>
                      {seat.stack != null ? <span className="seat-stack">${formatNumber(seat.stack)}</span> : null}
                    </div>
                    {seat.action ? <div className="seat-action">{seat.action}</div> : null}
                  </div>
                  {seat.dealer ? <div className="dealer-chip">D</div> : null}
                </div>
              </div>
            ))}
          </div>
        </div>
      </div>
    </section>
  );
}

function TablePlayersEditor({ players, onChange, onSelect }: {
  players: TablePlayer[];
  onChange: (players: TablePlayer[]) => void;
  onSelect: (player: TablePlayer) => void;
}) {
  const addPlayer = () => {
    if (players.length >= 8) return;
    const legend = nextLegend(players.map((player) => ({ player: player.name })));
    onChange([
      ...players,
      {
        id: `player-${Date.now()}`,
        position: nextFreePosition(players),
        name: legend.name,
        stack: 10000,
        profile: legend.type,
        action: 'Waiting'
      }
    ]);
  };

  return (
    <div className="editor-block">
      <div className="editor-header">
        <h3>Table players</h3>
        <div className="editor-tools">
          <span>{players.length}/8</span>
          <button type="button" className="icon-button" title="Add" disabled={players.length >= 8} onClick={addPlayer}>
            <Plus size={16} />
          </button>
        </div>
      </div>
      <div className="table-scroll short">
        <table>
          <thead><tr><th>Pos</th><th>Player</th><th>Stack</th><th>Profile</th><th>Active</th><th /></tr></thead>
          <tbody>
            {players.map((row, index) => (
              <tr key={row.id}>
                <td><Select value={row.position} values={tablePositions} onChange={(position) => updateRow(players, index, { position }, onChange)} /></td>
                <td><input value={row.name} onChange={(event) => updateRow(players, index, { name: event.target.value }, onChange)} /></td>
                <td><NumberInput value={row.stack} onChange={(stack) => updateRow(players, index, { stack }, onChange)} /></td>
                <td><Select value={row.profile} values={profiles} onChange={(profile) => updateRow(players, index, { profile }, onChange)} /></td>
                <td><input type="checkbox" checked={Boolean(row.active)} onChange={(event) => updateRow(players, index, { active: event.target.checked }, onChange)} /></td>
                <td>
                  <div className="row-actions">
                    <button type="button" onClick={() => onSelect(row)}>Use</button>
                    <RemoveButton onClick={() => onChange(players.filter((_, rowIndex) => rowIndex !== index))} />
                  </div>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}

function PlayingCard({ card, compact = false }: { card: string; compact?: boolean }) {
  const rank = card.slice(0, -1).toUpperCase();
  const suit = card.slice(-1).toUpperCase();
  return (
    <div className={`playing-card ${compact ? 'compact' : ''} ${isRed(card) ? 'red' : ''}`}>
      <strong>{rank}</strong>
      <span>{suit}</span>
    </div>
  );
}

function CardPicker({ title, selected, disabled, max, onChange }: {
  title: string;
  selected: string[];
  disabled: Set<string>;
  max: number;
  onChange: (cards: string[]) => void;
}) {
  return (
    <div className="card-picker">
      <div className="picker-title">
        <span>{title}</span>
        <strong>{selected.join(' ') || '-'}</strong>
      </div>
      <div className="deck-grid">
        {allCards.map((card) => {
          const isSelected = selected.includes(card);
          const isDisabled = !isSelected && (disabled.has(card) || selected.length >= max || max === 0);
          return (
            <button
              key={card}
              type="button"
              className={`card-button ${isSelected ? 'selected' : ''} ${isRed(card) ? 'red' : ''}`}
              disabled={isDisabled}
              onClick={() => {
                if (isSelected) onChange(selected.filter((value) => value !== card));
                else onChange([...selected, card]);
              }}
            >
              {card.toUpperCase()}
            </button>
          );
        })}
      </div>
    </div>
  );
}

function ActionEditor({ rows, onChange }: { rows: ActionRequest[]; onChange: (rows: ActionRequest[]) => void }) {
  return (
    <EditorBlock
      title="Actions"
      onAdd={() => onChange([...rows, { player: 'Villain', type: 'RAISE', size: 10, street: 'FLOP', voluntary: true, potBefore: 50 }])}
    >
      <div className="table-scroll">
        <table>
          <thead>
            <tr><th>Player</th><th>Type</th><th>Size</th><th>Street</th><th>Pot before</th><th>Vol.</th><th /></tr>
          </thead>
          <tbody>
            {rows.map((row, index) => (
              <tr key={index}>
                <td><input value={row.player} onChange={(event) => updateRow(rows, index, { player: event.target.value }, onChange)} /></td>
                <td><Select value={row.type} values={actions} onChange={(type) => updateRow(rows, index, { type }, onChange)} /></td>
                <td><NumberInput value={row.size} onChange={(size) => updateRow(rows, index, { size }, onChange)} /></td>
                <td><Select value={row.street} values={streets} onChange={(street) => updateRow(rows, index, { street }, onChange)} /></td>
                <td><NumberInput value={row.potBefore} onChange={(potBefore) => updateRow(rows, index, { potBefore }, onChange)} /></td>
                <td><input type="checkbox" checked={row.voluntary} onChange={(event) => updateRow(rows, index, { voluntary: event.target.checked }, onChange)} /></td>
                <td><RemoveButton onClick={() => onChange(rows.filter((_, rowIndex) => rowIndex !== index))} /></td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </EditorBlock>
  );
}

function OpponentProfilesEditor({ rows, onChange }: {
  rows: AdviceRequest['opponentProfiles'];
  onChange: (rows: AdviceRequest['opponentProfiles']) => void;
}) {
  return (
    <EditorBlock
      title="Opponent profiles"
      onAdd={() => {
        const legend = nextLegend(rows);
        onChange([...rows, { player: legend.name, type: legend.type, confidence: 'HIGH' }]);
      }}
    >
      <div className="table-scroll">
        <table>
          <thead><tr><th>Player</th><th>Type</th><th>Confidence</th><th /></tr></thead>
          <tbody>
            {rows.map((row, index) => (
              <tr key={index}>
                <td><input value={row.player} onChange={(event) => updateRow(rows, index, { player: event.target.value }, onChange)} /></td>
                <td><Select value={row.type} values={profiles} onChange={(type) => updateRow(rows, index, { type }, onChange)} /></td>
                <td><Select value={row.confidence} values={confidences} onChange={(confidence) => updateRow(rows, index, { confidence }, onChange)} /></td>
                <td><RemoveButton onClick={() => onChange(rows.filter((_, rowIndex) => rowIndex !== index))} /></td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </EditorBlock>
  );
}

function PlayedHandsEditor({ rows, player, onChange }: {
  rows: PlayedHandRequest[];
  player: string;
  onChange: (rows: PlayedHandRequest[]) => void;
}) {
  const blank = (): PlayedHandRequest => ({
    player: player || 'Villain',
    voluntaryPutIn: false,
    preflopRaise: false,
    threeBet: false,
    facedThreeBet: false,
    foldedToThreeBet: false,
    continuationBetOpportunity: false,
    continuationBet: false,
    wentToShowdown: false
  });
  return (
    <EditorBlock title="Played hands" onAdd={() => onChange([...rows, blank()])}>
      <div className="table-scroll tall">
        <table>
          <thead><tr><th>Player</th><th>VPIP</th><th>PFR</th><th>3B</th><th>F3B</th><th>CBET</th><th>WTSD</th><th /></tr></thead>
          <tbody>
            {rows.map((row, index) => (
              <tr key={index}>
                <td><input value={row.player} onChange={(event) => updateRow(rows, index, { player: event.target.value }, onChange)} /></td>
                <BoolCell rows={rows} index={index} field="voluntaryPutIn" onChange={onChange} />
                <BoolCell rows={rows} index={index} field="preflopRaise" onChange={onChange} />
                <BoolCell rows={rows} index={index} field="threeBet" onChange={onChange} />
                <BoolCell rows={rows} index={index} field="foldedToThreeBet" onChange={onChange} />
                <BoolCell rows={rows} index={index} field="continuationBet" onChange={onChange} />
                <BoolCell rows={rows} index={index} field="wentToShowdown" onChange={onChange} />
                <td><RemoveButton onClick={() => onChange(rows.filter((_, rowIndex) => rowIndex !== index))} /></td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </EditorBlock>
  );
}

function StatsEditor({ rows, onChange }: { rows: PlayerStatRequest[]; onChange: (rows: PlayerStatRequest[]) => void }) {
  return (
    <EditorBlock title="Player stats" onAdd={() => onChange([...rows, { player: 'Villain', name: 'VPIP', value: 20 }])}>
      <div className="table-scroll short">
        <table>
          <thead><tr><th>Player</th><th>Name</th><th>Value</th><th /></tr></thead>
          <tbody>
            {rows.map((row, index) => (
              <tr key={index}>
                <td><input value={row.player} onChange={(event) => updateRow(rows, index, { player: event.target.value }, onChange)} /></td>
                <td><input value={row.name} onChange={(event) => updateRow(rows, index, { name: event.target.value }, onChange)} /></td>
                <td><NumberInput value={row.value} onChange={(value) => updateRow(rows, index, { value }, onChange)} /></td>
                <td><RemoveButton onClick={() => onChange(rows.filter((_, rowIndex) => rowIndex !== index))} /></td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </EditorBlock>
  );
}

function PotEventsEditor({ title, rows, onChange }: { title: string; rows: PotEventRequest[]; onChange: (rows: PotEventRequest[]) => void }) {
  return (
    <EditorBlock title={title} onAdd={() => onChange([...rows, { player: 'self', amount: 100, timestamp: 0 }])}>
      <CompactEvents rows={rows} onChange={onChange} />
    </EditorBlock>
  );
}

function CompactEvents<T extends PotEventRequest>({ rows, onChange }: { rows: T[]; onChange: (rows: T[]) => void }) {
  return (
    <div className="table-scroll short">
      <table>
        <thead><tr><th>Player</th><th>Amount</th><th>Timestamp ms</th><th /></tr></thead>
        <tbody>
          {rows.map((row, index) => (
            <tr key={index}>
              <td><input value={row.player} onChange={(event) => updateRow(rows, index, { player: event.target.value } as Partial<T>, onChange)} /></td>
              <td><NumberInput value={row.amount} onChange={(amount) => updateRow(rows, index, { amount } as Partial<T>, onChange)} /></td>
              <td><NumberInput value={row.timestamp} onChange={(timestamp) => updateRow(rows, index, { timestamp } as Partial<T>, onChange)} /></td>
              <td><RemoveButton onClick={() => onChange(rows.filter((_, rowIndex) => rowIndex !== index))} /></td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}

function PlayerEventsEditor({ rows, onChange }: { rows: PlayerActionEventRequest[]; onChange: (rows: PlayerActionEventRequest[]) => void }) {
  return (
    <EditorBlock title="Player actions" onAdd={() => onChange([...rows, { player: 'self', type: 'RAISE', size: 100, atypicalForPlayer: true, decisionMillis: 1200, timestamp: 0 }])}>
      <div className="table-scroll short">
        <table>
          <thead><tr><th>Player</th><th>Type</th><th>Size</th><th>Atypical</th><th>Decision ms</th><th>Timestamp</th><th /></tr></thead>
          <tbody>
            {rows.map((row, index) => (
              <tr key={index}>
                <td><input value={row.player} onChange={(event) => updateRow(rows, index, { player: event.target.value }, onChange)} /></td>
                <td><Select value={row.type} values={actions} onChange={(type) => updateRow(rows, index, { type }, onChange)} /></td>
                <td><NumberInput value={row.size} onChange={(size) => updateRow(rows, index, { size }, onChange)} /></td>
                <td><input type="checkbox" checked={row.atypicalForPlayer} onChange={(event) => updateRow(rows, index, { atypicalForPlayer: event.target.checked }, onChange)} /></td>
                <td><NumberInput value={row.decisionMillis} onChange={(decisionMillis) => updateRow(rows, index, { decisionMillis }, onChange)} /></td>
                <td><NumberInput value={row.timestamp} onChange={(timestamp) => updateRow(rows, index, { timestamp }, onChange)} /></td>
                <td><RemoveButton onClick={() => onChange(rows.filter((_, rowIndex) => rowIndex !== index))} /></td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </EditorBlock>
  );
}

function ShowdownEditor({ rows, onChange }: { rows: ShowdownEventRequest[]; onChange: (rows: ShowdownEventRequest[]) => void }) {
  return (
    <EditorBlock title="Showdowns" onAdd={() => onChange([...rows, { player: 'Villain', bluff: true, timestamp: 0 }])}>
      <div className="table-scroll short">
        <table>
          <thead><tr><th>Player</th><th>Bluff</th><th>Timestamp</th><th /></tr></thead>
          <tbody>
            {rows.map((row, index) => (
              <tr key={index}>
                <td><input value={row.player} onChange={(event) => updateRow(rows, index, { player: event.target.value }, onChange)} /></td>
                <td><input type="checkbox" checked={row.bluff} onChange={(event) => updateRow(rows, index, { bluff: event.target.checked }, onChange)} /></td>
                <td><NumberInput value={row.timestamp} onChange={(timestamp) => updateRow(rows, index, { timestamp }, onChange)} /></td>
                <td><RemoveButton onClick={() => onChange(rows.filter((_, rowIndex) => rowIndex !== index))} /></td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </EditorBlock>
  );
}

function ResultPanel({ run, fallback }: { run: AppRunResponse<AdviceResponse> | null; fallback: string }) {
  const response = run?.response;
  return (
    <div className="panel result-panel">
      <PanelTitle icon={<Activity size={18} />} title="Result" />
      {response?.recommendation ? (
        <>
          <div className="recommendation">
            <span>{response.recommendation.action}</span>
            <strong>{response.recommendation.size > 0 ? formatNumber(response.recommendation.size) : '-'}</strong>
            <p>{response.recommendation.explanation}</p>
          </div>
          <div className="fact-grid">
            <Fact label="Hand" value={response.handStrength?.category} />
            <Fact label="Situation" value={response.situation?.type} />
            <Fact label="Texture" value={response.boardTexture?.type} />
            <Fact label="Pot odds" value={response.potOdds ? `${formatNumber(response.potOdds.requiredEquityPercent)}%` : undefined} />
            <Fact label="SPR" value={response.stackToPotRatio ? formatNumber(response.stackToPotRatio.spr) : undefined} />
            <Fact label="Draws" value={response.draws?.map((draw) => draw.type).join(', ') || '-'} />
          </div>
          <AppliedTemplates templates={run?.appliedTemplates ?? []} />
          <JsonDetails value={run} />
        </>
      ) : (
        <EmptyState text={fallback} />
      )}
    </div>
  );
}

function ProfileResult({ run }: { run: AppRunResponse<ProfileResponse> | null }) {
  const response = run?.response;
  return (
    <div className="panel result-panel">
      <PanelTitle icon={<UserRound size={18} />} title="Profile result" />
      {response ? (
        <>
          <div className="fact-grid">
            <Fact label="Player" value={response.profile?.player} />
            <Fact label="Profile" value={response.profile?.type} />
            <Fact label="Confidence" value={response.profile?.confidence} />
          </div>
          <StatsMap stats={response.playerStats ?? {}} />
          <JsonDetails value={run} />
        </>
      ) : (
        <EmptyState text="Nema profila za prikaz." />
      )}
    </div>
  );
}

function AlertsResult({ run }: { run: AppRunResponse<AlertResponse> | null }) {
  const response = run?.response;
  const alerts = useMemo(() => response ? flattenAlerts(response) : [], [response]);
  return (
    <div className="panel result-panel">
      <PanelTitle icon={<AlertTriangle size={18} />} title="Alert result" />
      {response ? (
        <>
          <div className="alert-list">
            {alerts.length > 0 ? alerts.map((alert, index) => (
              <div className="alert-card" key={`${alert.kind}-${index}`}>
                <span>{alert.kind}</span>
                <strong>{alert.player}</strong>
                <p>{alert.message || alert.kind}</p>
              </div>
            )) : <EmptyState text="Nema alert-a." />}
          </div>
          <JsonDetails value={run} />
        </>
      ) : (
        <EmptyState text="Nema alert rezultata." />
      )}
    </div>
  );
}

function TemplateRow({ template, onToggle, onDelete }: { template: StrategyTemplate; onToggle: () => void; onDelete: () => void }) {
  return (
    <div className="template-row">
      <div>
        <strong>{template.name}</strong>
        <span>{template.type}</span>
      </div>
      <div className="template-meta">
        <span>{template.value}</span>
        <button type="button" onClick={onToggle}>{template.enabled ? 'On' : 'Off'}</button>
        <button type="button" className="icon-button danger" title="Delete" onClick={onDelete}><Trash2 size={16} /></button>
      </div>
    </div>
  );
}

function AppliedTemplates({ templates }: { templates: AppRunResponse['appliedTemplates'] }) {
  if (templates.length === 0) return null;
  return (
    <div className="applied">
      {templates.map((template) => (
        <span key={template.id}>{template.name}: {template.effect}</span>
      ))}
    </div>
  );
}

function StatsMap({ stats }: { stats: Record<string, number> }) {
  return (
    <div className="stats-map">
      {Object.entries(stats).map(([key, value]) => (
        <div key={key}>
          <span>{key}</span>
          <strong>{formatNumber(value)}</strong>
        </div>
      ))}
    </div>
  );
}

function Distribution({ title, values }: { title: string; values: Record<string, number> }) {
  const entries = Object.entries(values);
  return (
    <div className="subpanel">
      <h3>{title}</h3>
      {entries.length > 0 ? entries.map(([key, value]) => (
        <div className="distribution-row" key={key}>
          <span>{key}</span>
          <strong>{value}</strong>
        </div>
      )) : <EmptyState text="Nema podataka." />}
    </div>
  );
}

function Metric({ label, value }: { label: string; value: number }) {
  return (
    <div className="metric">
      <span>{label}</span>
      <strong>{value}</strong>
    </div>
  );
}

function EditorBlock({ title, onAdd, children }: { title: string; onAdd: () => void; children: React.ReactNode }) {
  return (
    <div className="editor-block">
      <div className="editor-header">
        <h3>{title}</h3>
        <button type="button" className="icon-button" title="Add" onClick={onAdd}><Plus size={16} /></button>
      </div>
      {children}
    </div>
  );
}

function PanelTitle({ icon, title }: { icon: React.ReactNode; title: string }) {
  return <div className="panel-title">{icon}<h2>{title}</h2></div>;
}

function Field({ label, children }: { label: string; children: React.ReactNode }) {
  return <label className="field"><span>{label}</span>{children}</label>;
}

function NumberInput({ value, onChange, step = 1 }: { value: number; onChange: (value: number) => void; step?: number }) {
  return <input type="number" step={step} value={Number.isFinite(value) ? value : 0} onChange={(event) => onChange(Number(event.target.value))} />;
}

function Select<T extends string>({ value, values, onChange }: { value: T; values: readonly T[]; onChange: (value: T) => void }) {
  return (
    <select value={value} onChange={(event) => onChange(event.target.value as T)}>
      {values.map((item) => <option key={item}>{item}</option>)}
    </select>
  );
}

function RemoveButton({ onClick }: { onClick: () => void }) {
  return <button type="button" className="icon-button danger" title="Remove" onClick={onClick}><Trash2 size={15} /></button>;
}

function BoolCell<T extends Record<string, unknown>>({ rows, index, field, onChange }: {
  rows: T[];
  index: number;
  field: keyof T;
  onChange: (rows: T[]) => void;
}) {
  return (
    <td>
      <input
        type="checkbox"
        checked={Boolean(rows[index][field])}
        onChange={(event) => updateRow(rows, index, { [field]: event.target.checked } as Partial<T>, onChange)}
      />
    </td>
  );
}

function Fact({ label, value }: { label: string; value?: string | number | null }) {
  return (
    <div className="fact">
      <span>{label}</span>
      <strong>{value ?? '-'}</strong>
    </div>
  );
}

function EmptyState({ text }: { text: string }) {
  return <div className="empty">{text}</div>;
}

function ErrorLine({ error }: { error: unknown }) {
  if (!error) return null;
  return <div className="error-line">{error instanceof Error ? error.message : 'Neocekivana greska'}</div>;
}

function JsonDetails({ value }: { value: unknown }) {
  return (
    <details className="json-details">
      <summary>JSON</summary>
      <JsonBlock value={value} />
    </details>
  );
}

function JsonBlock({ value }: { value: unknown }) {
  return <pre className="json-block">{JSON.stringify(value, null, 2)}</pre>;
}

function updateRow<T>(rows: T[], index: number, patch: Partial<T>, onChange: (rows: T[]) => void) {
  onChange(rows.map((row, rowIndex) => rowIndex === index ? { ...row, ...patch } : row));
}

function boardLimit(street: AdviceRequest['street']) {
  if (street === 'PREFLOP') return 0;
  if (street === 'FLOP') return 3;
  if (street === 'TURN') return 4;
  return 5;
}

function nextFreePosition(players: TablePlayer[]) {
  const used = new Set(players.map((player) => player.position));
  return tablePositions.find((position) => !used.has(position)) ?? tablePositions[players.length % tablePositions.length];
}

function isRed(card: string) {
  return card.endsWith('h') || card.endsWith('d');
}

function seatInitials(player: string) {
  return player
    .split(/\s+/)
    .filter(Boolean)
    .slice(0, 2)
    .map((part) => part[0]?.toUpperCase())
    .join('');
}

function formatNumber(value: number) {
  return new Intl.NumberFormat('sr-RS', { maximumFractionDigits: 2 }).format(value);
}

function formatDate(value: string) {
  return new Intl.DateTimeFormat('sr-RS', { dateStyle: 'short', timeStyle: 'short' }).format(new Date(value));
}

function summarizeRun(run: AppRunResponse) {
  if (run.type === 'ADVICE') {
    const response = run.response as AdviceResponse;
    return response.recommendation ? `${response.recommendation.action} ${response.recommendation.size || ''}` : 'No recommendation';
  }
  if (run.type === 'PROFILE') {
    const response = run.response as ProfileResponse;
    return response.profile ? `${response.profile.player} ${response.profile.type}` : 'No profile';
  }
  const response = run.response as AlertResponse;
  return `${flattenAlerts(response).length} alert(s)`;
}

function flattenAlerts(response: AlertResponse) {
  return [
    ...response.tiltAlerts.map((item) => ({ kind: 'TILT_ALERT', ...item })),
    ...response.heaterAlerts.map((item) => ({ kind: 'HEATER_ALERT', ...item })),
    ...response.coolerAlerts.map((item) => ({ kind: 'COOLER_ALERT', ...item })),
    ...response.suspiciousBehaviorAlerts.map((item) => ({ kind: 'SUSPICIOUS_BEHAVIOR', ...item })),
    ...response.opponentStyleShifts.map((item) => ({ kind: 'OPPONENT_STYLE_SHIFT', ...item })),
    ...response.bluffFrequencyAnomalies.map((item) => ({ kind: 'BLUFF_FREQUENCY_ANOMALY', player: item.player, message: 'Bluff anomaly' }))
  ];
}

function invalidateSessionData(queryClient: ReturnType<typeof useQueryClient>, sessionId?: string) {
  queryClient.invalidateQueries({ queryKey: ['runs', sessionId] });
  queryClient.invalidateQueries({ queryKey: ['report', sessionId] });
  queryClient.invalidateQueries({ queryKey: ['sessions'] });
}

export default App;
