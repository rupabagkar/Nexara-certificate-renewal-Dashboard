import { apiRequest } from './apiClient';

/**
 * PATCH /api/v1/approvals/{approvalId}/escalated-decision
 */
export async function updateEscalatedDecision(body: Record<string, unknown>, approvalId?: string | number) {
  return apiRequest('PATCH', `/api/v1/approvals/${encodeURIComponent(String(approvalId ?? ''))}/escalated-decision`, { body });
}
