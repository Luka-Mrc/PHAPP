import type {
  AdviceRequest,
  AdviceResponse,
  AlertRequest,
  AlertResponse,
  AppRunResponse,
  ProfileRequest,
  ProfileResponse,
  ReportSummary,
  RunType,
  SessionResponse,
  StrategyTemplate,
  TemplateType
} from './types';

type JsonBody = Record<string, unknown>;

async function request<T>(path: string, init: RequestInit = {}): Promise<T> {
  const response = await fetch(path, {
    ...init,
    headers: {
      'Content-Type': 'application/json',
      ...(init.headers ?? {})
    }
  });
  if (!response.ok) {
    const body = await response.json().catch(() => null);
    const message = body?.error ?? `${response.status} ${response.statusText}`;
    throw new Error(message);
  }
  if (response.status === 204) {
    return undefined as T;
  }
  return response.json() as Promise<T>;
}

export const api = {
  health: () => request<{ status: string }>('/api/advisor/health'),

  sessions: () => request<SessionResponse[]>('/api/app/sessions'),
  createSession: (body: { name: string; description?: string }) =>
    request<SessionResponse>('/api/app/sessions', { method: 'POST', body: JSON.stringify(body) }),
  deleteSession: (id: string) => request<void>(`/api/app/sessions/${id}`, { method: 'DELETE' }),

  runAdvice: (sessionId: string, label: string, payload: AdviceRequest) =>
    request<AppRunResponse<AdviceResponse>>('/api/app/runs/advice', {
      method: 'POST',
      body: JSON.stringify({ sessionId, label, payload })
    }),
  runProfile: (sessionId: string, label: string, payload: ProfileRequest) =>
    request<AppRunResponse<ProfileResponse>>('/api/app/runs/profile', {
      method: 'POST',
      body: JSON.stringify({ sessionId, label, payload })
    }),
  runAlerts: (sessionId: string, label: string, payload: AlertRequest) =>
    request<AppRunResponse<AlertResponse>>('/api/app/runs/alerts', {
      method: 'POST',
      body: JSON.stringify({ sessionId, label, payload })
    }),
  runs: (sessionId?: string, type?: RunType, limit = 50) => {
    const params = new URLSearchParams();
    if (sessionId) params.set('sessionId', sessionId);
    if (type) params.set('type', type);
    params.set('limit', String(limit));
    return request<AppRunResponse[]>(`/api/app/runs?${params.toString()}`);
  },

  templates: () => request<StrategyTemplate[]>('/api/app/strategy-templates'),
  createTemplate: (body: { name: string; type: TemplateType; value: number; priority: number; enabled: boolean; description?: string }) =>
    request<StrategyTemplate>('/api/app/strategy-templates', { method: 'POST', body: JSON.stringify(body satisfies JsonBody) }),
  updateTemplate: (id: string, body: Partial<{ name: string; type: TemplateType; value: number; priority: number; enabled: boolean; description: string }>) =>
    request<StrategyTemplate>(`/api/app/strategy-templates/${id}`, { method: 'PATCH', body: JSON.stringify(body) }),
  deleteTemplate: (id: string) => request<void>(`/api/app/strategy-templates/${id}`, { method: 'DELETE' }),

  reportSummary: (sessionId?: string) => {
    const params = new URLSearchParams();
    if (sessionId) params.set('sessionId', sessionId);
    return request<ReportSummary>(`/api/app/reports/summary?${params.toString()}`);
  }
};
