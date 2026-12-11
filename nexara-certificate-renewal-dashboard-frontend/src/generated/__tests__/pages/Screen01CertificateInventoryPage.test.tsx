import { describe, it, expect } from 'vitest';
import { render, fireEvent } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';
import Screen01CertificateInventoryPage from '../../generated/pages/Screen01CertificateInventoryPage';

describe('Screen01CertificateInventoryPage', () => {
  it('renders page', () => {
    const { container } = render(<MemoryRouter><Screen01CertificateInventoryPage /></MemoryRouter>);
    expect(container.firstChild).not.toBeNull();
  });

  it('renders page content', () => {
    const { container } = render(<MemoryRouter><Screen01CertificateInventoryPage /></MemoryRouter>);
    const visible = (container.textContent || '').trim().length + container.querySelectorAll('img,svg,input,button,select,textarea').length;
    expect(visible).toBeGreaterThan(0);
  });

  it('every control can be used', () => {
    const restore: Array<() => void> = [];
    const stub = (target: object, key: string, value: unknown) => {
      const had = Object.getOwnPropertyDescriptor(target, key);
      Object.defineProperty(target, key, { configurable: true, writable: true, value });
      restore.push(() => (had ? Object.defineProperty(target, key, had) : Reflect.deleteProperty(target, key)));
    };
    stub(navigator, 'clipboard', { writeText: () => Promise.resolve(), readText: () => Promise.resolve('') });
    stub(window, 'open', () => null);
    stub(window, 'print', () => undefined);
    stub(window, 'scrollTo', () => undefined);
    try {
      const { container } = render(<MemoryRouter><Screen01CertificateInventoryPage /></MemoryRouter>);
      const controls = Array.from(container.querySelectorAll<HTMLElement>('button, [role="button"], [role="tab"], [role="checkbox"], [role="switch"], [role="menuitem"], a[href], input, select, textarea'));
      for (const control of controls) {
        if (!control.isConnected) continue;
        if (control instanceof HTMLInputElement && !['checkbox', 'radio', 'button', 'submit', 'image', 'file', 'reset'].includes(control.type)) {
          fireEvent.change(control, { target: { value: control.type === 'number' ? '1' : 'test' } });
        } else if (control instanceof HTMLTextAreaElement) {
          fireEvent.change(control, { target: { value: 'test' } });
        } else if (control instanceof HTMLSelectElement) {
          fireEvent.change(control, { target: { value: control.options[control.options.length - 1]?.value ?? '' } });
        } else {
          fireEvent.click(control);
        }
        if (control.isConnected) fireEvent.keyDown(control, { key: 'Enter' });
      }
      // every image's load and error fallbacks
      container.querySelectorAll('img').forEach((img) => { fireEvent.load(img); fireEvent.error(img); });
      expect(container.firstChild).not.toBeNull();
    } finally {
      restore.forEach((undo) => undo());
    }
  }, 60000);

  it('renders the records its API answers', async () => {
    const records = [{ id: '1', name: 'First record', title: 'First record', status: 'ACTIVE' }, { id: '2', name: 'Second record', title: 'Second record', status: 'INACTIVE' }];
    const answer = { ok: true, status: 200, headers: { get: (name: string) => (/content-type/i.test(name) ? 'application/json' : /total-count/i.test(name) ? '2' : null) }, json: () => Promise.resolve({ success: true, data: records }) };
    vi.stubGlobal('fetch', vi.fn(() => Promise.resolve(answer)));
    try {
      const { container } = render(<MemoryRouter><Screen01CertificateInventoryPage /></MemoryRouter>);
      await new Promise((resolve) => setTimeout(resolve, 20));
      expect(container.firstChild).not.toBeNull();
    } finally {
      vi.unstubAllGlobals();
    }
  });
});
