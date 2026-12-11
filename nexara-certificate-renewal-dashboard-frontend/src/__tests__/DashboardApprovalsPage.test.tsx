/**
 * DashboardApprovalsPage Component Tests
 */
import { describe, it, expect } from 'vitest';
import { renderWithProviders } from './utils/testUtils';
import DashboardApprovalsPage from '@/pages/DashboardApprovalsPage';

describe('DashboardApprovalsPage', () => {
  it('renders without crashing', () => {
    const { container } = renderWithProviders(<DashboardApprovalsPage />);
    expect(container.firstChild).not.toBeNull();
  });

  it('renders page content', () => {
    const { container } = renderWithProviders(<DashboardApprovalsPage />);
    const visible = (container.textContent || '').trim().length + container.querySelectorAll('img,svg,input,button,select,textarea').length;
    expect(visible).toBeGreaterThan(0);
  });
});
