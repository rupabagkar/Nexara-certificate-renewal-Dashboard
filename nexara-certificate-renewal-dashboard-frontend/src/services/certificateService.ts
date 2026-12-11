import { apiRequest, isDevelopment } from './apiClient';
import type { QueryParams } from './apiClient';

/**
 * GET /api/v1/certificates
 */
export async function getCertificate(query?: QueryParams) {
  try {
    return await apiRequest('GET', `/api/v1/certificates`, { query });
  } catch (err) {
    if (!isDevelopment() || (err as { answered?: boolean } | null)?.answered) throw err;
    // No backend reachable - the design's sample data stands in (development only).
    console.warn('[Mock Data] getCertificate: backend unavailable - serving design sample mock data');
    return [
      {
        "certificateId": "CERT-2026-0481",
        "certificateName": "api.payments.acme-bank.internal",
        "affectedService": "Payments API Gateway",
        "expiryDate": "2026-12-02T14:00:00Z",
        "renewalSchedule": "2026-12-01",
        "renewalWindow": "01 Dec · 02:00–06:00 UTC",
        "status": "Escalated - Tier 2",
        "approvalId": "APR-4812",
        "failureId": "FAIL-2026-0481"
      },
      {
        "certificateId": "CERT-2026-0482",
        "certificateName": "sso.identity.acme-bank.com",
        "affectedService": "Identity SSO",
        "expiryDate": "2026-12-03T09:30:00Z",
        "renewalSchedule": "2026-12-02",
        "renewalWindow": "02 Dec · 01:00–05:00 UTC",
        "status": "Escalated - Tier 1",
        "approvalId": "APR-4813",
        "failureId": "FAIL-2026-0482"
      },
      {
        "certificateId": "CERT-2026-0483",
        "certificateName": "mq.events.acme-bank.internal",
        "affectedService": "Event Broker",
        "expiryDate": "2026-12-05T23:59:00Z",
        "renewalSchedule": "2026-12-04",
        "renewalWindow": "04 Dec · 00:00–04:00 UTC",
        "status": "Pending Approval",
        "approvalId": "APR-4814",
        "failureId": "FAIL-2026-0483"
      },
      {
        "certificateId": "CERT-2026-0484",
        "certificateName": "edge.cdn.acme-bank.com",
        "affectedService": "Public Edge CDN",
        "expiryDate": "2026-12-09T12:00:00Z",
        "renewalSchedule": "2026-12-07",
        "renewalWindow": "07 Dec · 03:00–07:00 UTC",
        "status": "Renewal Scheduled",
        "approvalId": "APR-4815",
        "failureId": "FAIL-2026-0484"
      },
      {
        "certificateId": "CERT-2026-0485",
        "certificateName": "vpn.gw.emea.acme-bank.internal",
        "affectedService": "Remote Access VPN",
        "expiryDate": "2026-12-18T08:00:00Z",
        "renewalSchedule": "2026-12-16",
        "renewalWindow": "16 Dec · 02:00–06:00 UTC",
        "status": "Renewal Failed",
        "approvalId": "APR-4816",
        "failureId": "FAIL-2026-0485"
      },
      {
        "certificateId": "CERT-2026-0486",
        "certificateName": "db.vault.acme-bank.internal",
        "affectedService": "Secrets Vault",
        "expiryDate": "2026-12-24T18:45:00Z",
        "renewalSchedule": "2026-12-22",
        "renewalWindow": "22 Dec · 01:00–05:00 UTC",
        "status": "Renewed",
        "approvalId": "APR-4817",
        "failureId": "FAIL-2026-0486"
      },
      {
        "certificateId": "CERT-2026-0487",
        "certificateName": "partner.api.acme-bank.com",
        "affectedService": "Partner API",
        "expiryDate": "2027-02-11T10:15:00Z",
        "renewalSchedule": "2027-02-09",
        "renewalWindow": "09 Feb · 02:00–06:00 UTC",
        "status": "Healthy",
        "approvalId": "APR-4818",
        "failureId": "FAIL-2026-0487"
      },
      {
        "certificateId": "CERT-2026-0488",
        "certificateName": "internal.registry.acme-bank.internal",
        "affectedService": "Container Registry",
        "expiryDate": "2027-03-02T07:00:00Z",
        "renewalSchedule": "2027-02-28",
        "renewalWindow": "28 Feb · 03:00–07:00 UTC",
        "status": "Healthy",
        "approvalId": "APR-4819",
        "failureId": "FAIL-2026-0488"
      },
      {
        "certificateId": "CERT-2026-0489",
        "certificateName": "ldap.dir.acme-bank.internal",
        "affectedService": "Directory Services",
        "expiryDate": "2027-03-14T06:30:00Z",
        "renewalSchedule": "2027-03-12",
        "renewalWindow": "12 Mar · 02:00–06:00 UTC",
        "status": "Healthy",
        "approvalId": "APR-4820",
        "failureId": "FAIL-2026-0489"
      },
      {
        "certificateId": "CERT-2026-0490",
        "certificateName": "smtp.relay.acme-bank.com",
        "affectedService": "Mail Relay",
        "expiryDate": "2027-03-28T11:20:00Z",
        "renewalSchedule": "2027-03-26",
        "renewalWindow": "26 Mar · 03:00–07:00 UTC",
        "status": "Healthy",
        "approvalId": "APR-4821",
        "failureId": "FAIL-2026-0490"
      }
    ];
  }
}
