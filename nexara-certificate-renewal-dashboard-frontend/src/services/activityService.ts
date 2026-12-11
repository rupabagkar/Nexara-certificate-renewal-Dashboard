import { apiRequest, isDevelopment } from './apiClient';
import type { QueryParams } from './apiClient';

/**
 * GET /api/v1/agents/activity
 */
export async function getActivity(query?: QueryParams) {
  try {
    return await apiRequest('GET', `/api/v1/agents/activity`, { query });
  } catch (err) {
    if (!isDevelopment() || (err as { answered?: boolean } | null)?.answered) throw err;
    // No backend reachable - the design's sample data stands in (development only).
    console.warn('[Mock Data] getActivity: backend unavailable - serving design sample mock data');
    return [
      {
        "activityId": "ACT-0001",
        "timestamp": "14:32:04",
        "agentName": "Notification Agent",
        "event": "Tier-1 escalation sent",
        "target": "payments-api.contoso.com",
        "outcome": "Sent"
      },
      {
        "activityId": "ACT-0002",
        "timestamp": "14:31:52",
        "agentName": "Discovery Agent",
        "event": "Inventory scan completed",
        "target": "Sample Target",
        "outcome": "Success"
      },
      {
        "activityId": "ACT-0003",
        "timestamp": "14:28:40",
        "agentName": "Deployment Agent",
        "event": "Deployment retry 2/3",
        "target": "Sample Target",
        "outcome": "Warning"
      },
      {
        "activityId": "ACT-0004",
        "timestamp": "14:21:09",
        "agentName": "Renewal Agent",
        "event": "Renewal completed",
        "target": "vpn.contoso.com",
        "outcome": "Success"
      },
      {
        "activityId": "ACT-0005",
        "timestamp": "14:06:11",
        "agentName": "Renewal Agent",
        "event": "CSR submission failed (CA timeout)",
        "target": "api-gateway.contoso.com",
        "outcome": "Error"
      },
      {
        "activityId": "ACT-0006",
        "timestamp": "13:58:27",
        "agentName": "Deployment Agent",
        "event": "Certificate installed",
        "target": "Sample Target",
        "outcome": "Success"
      },
      {
        "activityId": "ACT-0007",
        "timestamp": "13:44:02",
        "agentName": "Notification Agent",
        "event": "Pending-approval reminder",
        "target": "intranet.contoso.com",
        "outcome": "Sent"
      },
      {
        "activityId": "ACT-0008",
        "timestamp": "13:30:00",
        "agentName": "Discovery Agent",
        "event": "Inventory scan completed",
        "target": "Sample Target",
        "outcome": "Success"
      }
    ];
  }
}
