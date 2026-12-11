import { apiRequest, isDevelopment } from './apiClient';
import type { QueryParams } from './apiClient';

/**
 * GET /api/v1/approvals/{approvalId}/escalated
 */
export async function getEscalated(approvalId?: string | number, query?: QueryParams) {
  try {
    return await apiRequest('GET', `/api/v1/approvals/${encodeURIComponent(String(approvalId ?? ''))}/escalated`, { query });
  } catch (err) {
    if (!isDevelopment() || (err as { answered?: boolean } | null)?.answered) throw err;
    // No backend reachable - the design's sample data stands in (development only).
    console.warn('[Mock Data] getEscalated: backend unavailable - serving design sample mock data');
    return [
      {
        "approvalId": 42,
        "certificateName": "Sample Item",
        "affectedService": "Payments API Gateway",
        "affectedSystem": "14 dependent services",
        "expiryDate": "2026-12-03T10:12:28.411Z",
        "renewalWindow": "Sample Renewalwindow",
        "escalationTier": "Sample Escalationtier",
        "escalatedAt": "2026-12-03T10:12:28.411Z",
        "timeToExpiry": "Sample Timetoexpiry",
        "currentStatus": "Active"
      }
    ];
  }
}
