import { apiRequest } from './apiClient';

/**
 * POST /api/v1/escalations/tier2/trigger
 */
export async function createTrigger(body: Record<string, unknown>) {
  return apiRequest('POST', `/api/v1/escalations/tier2/trigger`, { body });
}

/**
 * POST /api/v1/escalations/tier1/trigger
 */
export async function createTrigger2(body: Record<string, unknown>) {
  return apiRequest('POST', `/api/v1/escalations/tier1/trigger`, { body });
}
