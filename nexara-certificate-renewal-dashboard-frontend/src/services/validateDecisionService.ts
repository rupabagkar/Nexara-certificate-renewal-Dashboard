import { apiRequest } from './apiClient';

/**
 * POST /api/v1/approvals/{approvalId}/validate-decision
 */
export async function createValidateDecision(body: Record<string, unknown>, approvalId?: string | number) {
  return apiRequest('POST', `/api/v1/approvals/${encodeURIComponent(String(approvalId ?? ''))}/validate-decision`, { body });
}
