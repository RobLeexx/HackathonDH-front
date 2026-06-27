import { mockScenario } from './mockScenario';
import type { CarbonEmissionSummary, DemoScenario, RoutePlan, ScenarioResult } from '../types/domain';

const API_BASE = import.meta.env.VITE_API_BASE_URL ?? '';

async function request<T>(path: string, options?: RequestInit): Promise<T> {
  const response = await fetch(`${API_BASE}${path}`, {
    headers: {
      'Content-Type': 'application/json',
      ...(options?.headers ?? {})
    },
    ...options
  });

  if (!response.ok) {
    throw new Error(`HTTP ${response.status}`);
  }
  return response.json() as Promise<T>;
}

export const ApiService = {
  async getScenario(): Promise<ScenarioResult> {
    try {
      const scenario = await request<DemoScenario>('/api/demo/scenario');
      return { scenario, isMock: false };
    } catch {
      return { scenario: mockScenario, isMock: true };
    }
  },

  async ingestDeliveries(payload: unknown): Promise<ScenarioResult> {
    try {
      const scenario = await request<DemoScenario>('/api/deliveries/ingest', {
        method: 'POST',
        body: JSON.stringify(payload)
      });
      return { scenario, isMock: false };
    } catch {
      return { scenario: mockScenario, isMock: true };
    }
  },

  async optimizeRoutes(): Promise<{ routes: RoutePlan[]; metrics: CarbonEmissionSummary; isMock: boolean }> {
    try {
      const result = await request<{ routes: RoutePlan[]; metrics: CarbonEmissionSummary }>('/api/routes/optimize', {
        method: 'POST'
      });
      return { ...result, isMock: false };
    } catch {
      return { routes: mockScenario.optimizedRoutes, metrics: mockScenario.metrics, isMock: true };
    }
  }
};

export const RouteScenarioService = {
  currentRoutes: () => request<RoutePlan[]>('/api/routes/current'),
  optimizedRoutes: () => request<RoutePlan[]>('/api/routes/optimized')
};

export const MetricsService = {
  summary: () => request<CarbonEmissionSummary>('/api/metrics/summary')
};
