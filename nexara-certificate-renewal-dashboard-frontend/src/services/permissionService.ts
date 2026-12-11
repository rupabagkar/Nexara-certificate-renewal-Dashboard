import { apiRequest, isDevelopment } from './apiClient';
import type { QueryParams } from './apiClient';

/**
 * GET /api/v1/users/me/permissions
 */
export async function getPermission(query?: QueryParams) {
  try {
    return await apiRequest('GET', `/api/v1/users/me/permissions`, { query });
  } catch (err) {
    if (!isDevelopment() || (err as { answered?: boolean } | null)?.answered) throw err;
    // No backend reachable - the story's response schema stands in (development only).
    console.warn('[Mock Data] getPermission: backend unavailable - serving synthetic mock data');
    return [
      {
        "userId": 42,
        "email": "Sample Email",
        "role": "Sample Role",
        "permissions": {
          "canViewInventory": true,
          "canViewFailures": true,
          "canViewApprovals": true,
          "canApproveReject": true,
          "canViewAgentHealth": true,
          "canViewAuditTrail": true,
          "canConfigureEscalation": true
        }
      }
    ];
  }
}
