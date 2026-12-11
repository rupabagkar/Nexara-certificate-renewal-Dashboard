import { defineConfig } from 'vitest/config';
import react from '@vitejs/plugin-react';
import path from 'path';

export default defineConfig({
  plugins: [react()],
  test: {
    globals: true,
    environment: 'jsdom',
    setupFiles: ['./src/__tests__/setup.ts',
    'src/generated/__tests__/setup.ts',
  ],
    // design/ holds the pipeline's rollback snapshot (a copy of src with its tests).
    exclude: ['e2e/**', '**/node_modules/**', '**/dist/**', 'design/**'],
    coverage: {
      provider: 'v8',
      reporter: ['text', 'json', 'html'],
      // The application's code - not its tests, test setup, type declarations or entry point.
      include: ['src/**/*.{ts,tsx}'],
      exclude: [
        'src/**/*.{test,spec}.{ts,tsx}',
        'src/**/__tests__/**',
        'src/**/*.d.ts',
        'src/types/**',
        'src/main.tsx',
        // data, not logic: the component manifest and the API mock fixtures
        'src/generated/componentRegistry.ts',
        'src/generated/api/mocks/**'
      ]
    }
  },
  resolve: {
    alias: {
      '@': path.resolve(__dirname, './src')
    }
  }
});
