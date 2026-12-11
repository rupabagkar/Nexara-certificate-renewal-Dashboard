/**
 * DashboardFailuresPage Component Tests
 */
import { describe, it, expect } from 'vitest';
import { renderWithProviders } from './utils/testUtils';
import DashboardFailuresPage from '@/pages/DashboardFailuresPage';

describe('DashboardFailuresPage', () => {
  it('renders without crashing', () => {
    const { container } = renderWithProviders(<DashboardFailuresPage />);
    expect(container.firstChild).not.toBeNull();
  });

  it('renders page content', () => {
    const { container } = renderWithProviders(<DashboardFailuresPage />);
    const visible = (container.textContent || '').trim().length + container.querySelectorAll('img,svg,input,button,select,textarea').length;
    expect(visible).toBeGreaterThan(0);
  });
});
