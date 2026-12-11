import { apiRequest, isDevelopment } from './apiClient';
import type { QueryParams } from './apiClient';

/**
 * GET /api/v1/escalations/config
 */
export async function getConfig(query?: QueryParams) {
  try {
    return await apiRequest('GET', `/api/v1/escalations/config`, { query });
  } catch (err) {
    if (!isDevelopment() || (err as { answered?: boolean } | null)?.answered) throw err;
    // No backend reachable - the story's response schema stands in (development only).
    console.warn('[Mock Data] getConfig: backend unavailable - serving synthetic mock data');
    return [
      {
        "tier1ThresholdHours": "Sample Tier1thresholdhours",
        "tier2ThresholdHours": "Sample Tier2thresholdhours",
        "lastUpdatedBy": "Sample Lastupdatedby",
        "lastUpdatedAt": "2026-12-03T10:12:28.347Z"
      }
    ];
  }
}
