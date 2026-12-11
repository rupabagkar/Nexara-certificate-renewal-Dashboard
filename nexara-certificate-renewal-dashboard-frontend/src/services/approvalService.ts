import { apiRequest, isDevelopment } from './apiClient';
import type { QueryParams } from './apiClient';

/**
 * GET /api/v1/approvals/{approvalId}
 */
export async function getApproval(approvalId?: string | number, query?: QueryParams) {
  try {
    return await apiRequest('GET', `/api/v1/approvals/${encodeURIComponent(String(approvalId ?? ''))}`, { query });
  } catch (err) {
    if (!isDevelopment() || (err as { answered?: boolean } | null)?.answered) throw err;
    // No backend reachable - the design's sample data stands in (development only).
    console.warn('[Mock Data] getApproval: backend unavailable - serving design sample mock data');
    return [
      {
        "approvalId": 42,
        "certificateName": "*.payments.acme-bank.internal",
        "affectedService": "Payments API Gateway",
        "affectedSystem": "PROD · Payments Cluster, eu-west-1",
        "expiryDate": "2026-12-01T09:15:00Z",
        "renewalWindow": "Mon 30 Nov 2026, 22:00–23:30 UTC",
        "currentStatus": "Pending approval",
        "escalationTier": "Sample Escalationtier",
        "timeToExpiry": "21 h 42 m"
      }
    ];
  }
}
