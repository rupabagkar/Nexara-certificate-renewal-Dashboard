import '@testing-library/jest-dom';

// jsdom has no matchMedia; components reading media queries need a stub.
if (typeof window !== 'undefined' && typeof window.matchMedia !== 'function') {
  (window as any).matchMedia = (query: string) => ({
    matches: false, media: query, onchange: null,
    addListener: () => {}, removeListener: () => {},
    addEventListener: () => {}, removeEventListener: () => {},
    dispatchEvent: () => false,
  });
}

// An in-memory Storage when the environment has no usable one.
for (const name of ['localStorage', 'sessionStorage']) {
  let usable = false;
  try { usable = typeof (globalThis as any)[name]?.getItem === 'function'; } catch { usable = false; }
  if (!usable) {
    const data = new Map<string, string>();
    const storage = {
      get length() { return data.size; },
      key: (i: number) => Array.from(data.keys())[i] ?? null,
      getItem: (k: string) => (data.has(k) ? (data.get(k) as string) : null),
      setItem: (k: string, v: string) => { data.set(k, String(v)); },
      removeItem: (k: string) => { data.delete(k); },
      clear: () => { data.clear(); },
    };
    Object.defineProperty(globalThis, name, { value: storage, configurable: true, writable: true });
  }
}
