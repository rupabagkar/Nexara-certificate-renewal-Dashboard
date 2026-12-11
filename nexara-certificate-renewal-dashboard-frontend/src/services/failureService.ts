import { apiRequest, isDevelopment } from './apiClient';
import type { QueryParams } from './apiClient';

/**
 * GET /api/v1/renewals/failures/{failureId}
 */
export async function getFailure(failureId?: string | number, query?: QueryParams) {
  try {
    return await apiRequest('GET', `/api/v1/renewals/failures/${encodeURIComponent(String(failureId ?? ''))}`, { query });
  } catch (err) {
    if (!isDevelopment() || (err as { answered?: boolean } | null)?.answered) throw err;
    // No backend reachable - the design's sample data stands in (development only).
    console.warn('[Mock Data] getFailure: backend unavailable - serving design sample mock data');
    return [
      {
        "failureId": "FAIL-2026-0481",
        "certificateName": "api-gateway.prod.contoso.com",
        "affectedService": "Payments API Gateway",
        "failedStage": "CSR submission to CA",
        "failureReason": "Sample Failurereason",
        "currentStatus": "Failed — awaiting human action",
        "deploymentStatus": "Not deployed",
        "rollbackStatus": "Rolled back",
        "requiredAction": "Remove the unauthorised SAN entry legacy.contoso.com from the CSR and resubmit, or request SAN authorisation from the CA administrator.",
        "timestamp": "Sample Timestamp"
      }
    ];
  }
}
