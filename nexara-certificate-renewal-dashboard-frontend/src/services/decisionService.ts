import { apiRequest } from './apiClient';

/**
 * POST /api/v1/approvals/{approvalId}/decision
 */
export async function createDecision(body: Record<string, unknown>, approvalId?: string | number) {
  return apiRequest('POST', `/api/v1/approvals/${encodeURIComponent(String(approvalId ?? ''))}/decision`, { body });
}
