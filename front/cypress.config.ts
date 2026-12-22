import coveragePlugin from 'cypress-monocart-coverage';

import { defineConfig } from 'cypress';

export default defineConfig({
  e2e: {
    baseUrl: 'http://localhost:4200',
    setupNodeEvents(on, config) {
      coveragePlugin(on, config, {
        outputDir: './coverage-e2e',
        // uniquement les bundles de ton application
        entryFilter: (entry: { url: string }) => /\/(main|chunk-[^/]+)\.js$/.test(entry.url),
        // uniquement tes sources
        sourceFilter: (path: string) => path.includes('src/'),
        reports: [['html', { subdir: 'istanbul' }], 'v8', 'console-summary', 'lcovonly'],
      });

      return config;
    },
  },
  env: {
    apiUrl: 'http://localhost:8080',
  },
});
