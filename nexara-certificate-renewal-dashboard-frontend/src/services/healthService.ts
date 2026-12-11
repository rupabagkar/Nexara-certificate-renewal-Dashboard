import { apiRequest, isDevelopment } from './apiClient';
import type { QueryParams } from './apiClient';

/**
 * GET /api/v1/agents/health
 */
export async function getHealth(query?: QueryParams) {
  try {
    return await apiRequest('GET', `/api/v1/agents/health`, { query });
  } catch (err) {
    if (!isDevelopment() || (err as { answered?: boolean } | null)?.answered) throw err;
    // No backend reachable - the design's sample data stands in (development only).
    console.warn('[Mock Data] getHealth: backend unavailable - serving design sample mock data');
    return [
      {
        "agentId": "AGT-04",
        "agentName": "Renewal Agent",
        "healthStatus": "Error",
        "lastActivityAt": "2026-11-30T14:06:11",
        "recentActivity": "CSR submission failed for api-gateway.contoso.com (CERT-2026-0481)",
        "errorCount": "Sample Errorcount"
      },
      {
        "agentId": "AGT-05",
        "agentName": "Deployment Agent",
        "healthStatus": "Warning",
        "lastActivityAt": "2026-11-30T14:28:40",
        "recentActivity": "Retry 2 of 3 deploying to lb-prod-02",
        "errorCount": "Sample Errorcount"
      },
      {
        "agentId": "AGT-06",
        "agentName": "Discovery Agent",
        "healthStatus": "Healthy",
        "lastActivityAt": "2026-11-30T14:31:52",
        "recentActivity": "Scanned 4 endpoints, discovered 12 certificates",
        "errorCount": "Sample Errorcount"
      },
      {
        "agentId": "AGT-07",
        "agentName": "Notification Agent",
        "healthStatus": "Healthy",
        "lastActivityAt": "2026-11-30T14:32:04",
        "recentActivity": "Sent 6 Teams notifications, 2 tier-1 escalations",
        "errorCount": "Sample Errorcount"
      }
    ];
  }
}
