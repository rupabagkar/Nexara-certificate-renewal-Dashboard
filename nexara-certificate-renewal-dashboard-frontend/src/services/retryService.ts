import { apiRequest } from './apiClient';

/**
 * POST /api/v1/renewals/failures/{failureId}/retry
 */
export async function createRetry(body: Record<string, unknown>, failureId?: string | number) {
  return apiRequest('POST', `/api/v1/renewals/failures/${encodeURIComponent(String(failureId ?? ''))}/retry`, { body });
}
