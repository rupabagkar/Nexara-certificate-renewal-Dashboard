/**
 * Mock Service Worker (MSW) Handlers
 * API mocks for testing
 */
import { http, HttpResponse } from 'msw';

export const handlers = [
  // Auth endpoints
  http.post('/api/auth/login', () => {
    return HttpResponse.json({
      token: 'mock-jwt-token',
      user: {
        id: 1,
        email: 'test@example.com',
        name: 'Test User'
      }
    });
  }),

  http.post('/api/auth/register', () => {
    return HttpResponse.json({
      token: 'mock-jwt-token',
      user: {
        id: 1,
        email: 'newuser@example.com',
        name: 'New User'
      }
    }, { status: 201 });
  }),
];
