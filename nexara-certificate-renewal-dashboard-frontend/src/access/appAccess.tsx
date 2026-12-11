// The story's role-based access (design/reports/app-access.json): the permissions loaded once when the app
// starts, each guarded screen opened only with its permission, and every element marked data-access="<permission>"
// hidden without it (all of them until the permissions are loaded). The backend still decides what each user may do.
import { createContext, useContext, useEffect, useState, type ReactNode } from 'react';
import { Navigate, useNavigate } from 'react-router-dom';
import { apiRequest } from '../services/apiClient';

type Permissions = Record<string, boolean>;
const FLAGS: string[] = ["canViewInventory","canViewFailures","canViewApprovals","canViewAgentHealth","canViewAuditTrail","canApproveReject"];
const HOLDER: string | null = "permissions";
const DENIED_ROUTE = "/dashboard/unauthorized";
const DENIED_ROUTE_EXISTS = true;

interface Access { ready: boolean; can: (flag: string) => boolean }
const AccessContext = createContext<Access>({ ready: false, can: () => false });

/** The permissions a response holds: under its holder ("permissions"), in a { data } envelope or not, its first record when a list. */
function permissionsOf(response: unknown): Permissions {
  const one = Array.isArray(response) ? response.find((r) => r && typeof r === 'object') : response;
  const body = one && typeof one === 'object' ? (one as Record<string, unknown>) : {};
  const wrapped = HOLDER && !(HOLDER in body) && body.data && typeof body.data === 'object' ? body.data : body;
  const first = Array.isArray(wrapped) ? wrapped.find((r) => r && typeof r === 'object') : wrapped;
  const inner = (first && typeof first === 'object' ? first : {}) as Record<string, unknown>;
  const held = HOLDER ? inner[HOLDER] : inner;
  return flagsOf(held);
}

/** Permission flags given as an object, a list of the granted names, or a text of either (JSON, or "a=true, b=false"). */
function flagsOf(held: unknown): Permissions {
  const yes = (v: unknown) => v === true || (typeof v === 'string' && /^(?:true|yes|1)$/i.test(v.trim())) || v === 1;
  if (Array.isArray(held)) return Object.fromEntries(held.filter((n) => typeof n === 'string').map((n) => [String(n).trim(), true]));
  if (held && typeof held === 'object') return Object.fromEntries(Object.entries(held as Record<string, unknown>).map(([k, v]) => [k, yes(v)]));
  if (typeof held !== 'string' || !held.trim()) return {};
  try { return flagsOf(JSON.parse(held)); } catch { /* not JSON: "{a=true, b=false}" or "a: true; b" */ }
  const out: Permissions = {};
  const unquote = (s: string) => s.trim().replace(/^["']+|["']+$/g, '');
  const body = held.trim().replace(/^[{[(]+/, '').replace(/]+$/, '').replace(/[})]+$/, '');
  for (const part of body.split(/[,;]/)) {
    const at = part.search(/[=:]/);
    const key = unquote(at < 0 ? part : part.slice(0, at));
    if (/^[A-Za-z_$][A-Za-z0-9_$]*$/.test(key)) out[key] = at < 0 ? true : yes(unquote(part.slice(at + 1)));
  }
  return out;
}

function hideRules(can: (flag: string) => boolean) {
  let style = document.getElementById('app-access-rules');
  if (!style) {
    style = document.createElement('style');
    style.id = 'app-access-rules';
    document.head.appendChild(style);
  }
  style.textContent = FLAGS.filter((f) => !can(f)).map((f) => '[data-access~="' + f + '"]{display:none!important}').join('\n');
}

export function AccessProvider({ children }: { children: ReactNode }) {
  const [permissions, setPermissions] = useState<Permissions | null>(null);
  const navigate = useNavigate();
  const can = (flag: string) => !!permissions && permissions[flag] === true;
  useEffect(() => {
    let live = true;
    hideRules(() => false);
    Promise.resolve(apiRequest("GET", "/api/v1/users/me/permissions"))
      .then((response) => { if (live) setPermissions(permissionsOf(response)); })
      .catch(() => {
        if (!live) return;
        setPermissions({});
        if (DENIED_ROUTE && DENIED_ROUTE_EXISTS) navigate(DENIED_ROUTE, { replace: true });
      });
    return () => { live = false; };
  }, [navigate]);
  useEffect(() => { if (permissions) hideRules((flag) => permissions[flag] === true); }, [permissions]);
  return <AccessContext.Provider value={{ ready: permissions !== null, can }}>{children}</AccessContext.Provider>;
}

export function useAccess(): Access {
  return useContext(AccessContext);
}

/** A screen opened only with `flag`: without it, the story's route for a user without access. */
export function RequireAccess({ flag, children }: { flag: string; children: ReactNode }) {
  const { ready, can } = useAccess();
  if (!ready) return null;
  if (can(flag)) return <>{children}</>;
  if (DENIED_ROUTE && DENIED_ROUTE_EXISTS) return <Navigate to={DENIED_ROUTE} replace />;
  return <p role="alert">You don&apos;t have access to this page.</p>;
}
