import { apiRequest, isDevelopment } from './apiClient';
import type { QueryParams } from './apiClient';

/**
 * POST /api/v1/audit-trail
 */
export async function createAuditTrail(body: Record<string, unknown>) {
  return apiRequest('POST', `/api/v1/audit-trail`, { body });
}

/**
 * GET /api/v1/audit-trail
 */
export async function getAuditTrail(query?: QueryParams) {
  try {
    return await apiRequest('GET', `/api/v1/audit-trail`, { query });
  } catch (err) {
    if (!isDevelopment() || (err as { answered?: boolean } | null)?.answered) throw err;
    // No backend reachable - the design's sample data stands in (development only).
    console.warn('[Mock Data] getAuditTrail: backend unavailable - serving design sample mock data');
    return [
      {
        "auditId": "AUD-2026-004815",
        "action": "Escalated - Tier 2",
        "actorType": "System",
        "actorId": "Escalation Engine",
        "certificateName": "payments-api.prod.contoso.com",
        "approvalId": "APR-2291",
        "outcome": "Escalated - Tier 2, notified Platform Owner + IT Operations Lead",
        "timestamp": "2026-11-30"
      },
      {
        "auditId": "AUD-2026-004802",
        "action": "Approval",
        "actorType": "Human",
        "actorId": "Priya Raman",
        "certificateName": "sso.gateway.contoso.com",
        "approvalId": "APR-2284",
        "outcome": "Approved",
        "timestamp": "2026-11-29"
      },
      {
        "auditId": "AUD-2026-004799",
        "action": "Rejection",
        "actorType": "Human",
        "actorId": "Marcus Dalley",
        "certificateName": "mq-broker-01.internal.contoso.com",
        "approvalId": "APR-2279",
        "outcome": "Rejected — CSR key size below policy",
        "timestamp": "2026-11-29"
      },
      {
        "auditId": "AUD-2026-004788",
        "action": "Escalated - Tier 1",
        "actorType": "System",
        "actorId": "Escalation Engine",
        "certificateName": "payments-api.prod.contoso.com",
        "approvalId": "APR-2291",
        "outcome": "Escalated - Tier 1, notified Platform Owner",
        "timestamp": "2026-11-28"
      },
      {
        "auditId": "AUD-2026-004771",
        "action": "Escalated - Tier 1",
        "actorType": "System",
        "actorId": "Escalation Engine",
        "certificateName": "api-gw.edge.contoso.com",
        "approvalId": "APR-2268",
        "outcome": "Escalated - Tier 1, notified Platform Owner",
        "timestamp": "2026-11-27"
      },
      {
        "auditId": "AUD-2026-004769",
        "action": "Escalated - Tier 1",
        "actorType": "System",
        "actorId": "Renewal Agent",
        "certificateName": "vpn.contoso.com",
        "approvalId": "APR-2262",
        "outcome": "Escalated - Tier 1, approval still Pending",
        "timestamp": "2026-11-26"
      },
      {
        "auditId": "AUD-2026-004754",
        "action": "Approval",
        "actorType": "Human",
        "actorId": "Priya Raman",
        "certificateName": "billing-portal.contoso.com",
        "approvalId": "APR-2255",
        "outcome": "Approved",
        "timestamp": "2026-11-26"
      },
      {
        "auditId": "AUD-2026-004741",
        "action": "Approval",
        "actorType": "Human",
        "actorId": "Marcus Dalley",
        "certificateName": "ldap-dir.contoso.com",
        "approvalId": "APR-2247",
        "outcome": "Approved",
        "timestamp": "2026-11-25"
      }
    ];
  }
}
