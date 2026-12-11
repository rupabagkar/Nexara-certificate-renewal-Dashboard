# Project structure

React application (Vite), organised by concern: routed screens in `pages`, screen parts in `components`, the reusable component library in `shared/components`, and one folder each for hooks, state, API access, types and helpers.

| Folder | What belongs here |
|---|---|
| `src/pages/` | Routed screens, one component per route. The pipeline generates screens here. |
| `src/components/` | Screen-specific building blocks, grouped per screen. |
| `src/components/layout/` | The application shell: header, footer, navigation, page frame. |
| `src/shared/components/` | Reusable presentational components generated from the Figma design (see README.md there). |
| `src/hooks/` | Reusable React hooks. |
| `src/contexts/` | React context providers for app-wide state. |
| `src/services/` | Business logic and integrations used by screens. |
| `src/api/` | HTTP clients for the backend, one module per resource. |
| `src/types/` | TypeScript types for domain data and API contracts. |
| `src/utils/` | Framework-free helper functions. |
| `src/config/` | Runtime configuration (API base URLs, feature flags). |
| `src/styles/` | Global style partials: tokens, typography, resets. |
| `src/assets/` | Images and fonts imported from code (static files go in public/). |

Created before scaffolding by Agent Studio; files the scaffold or a developer created are never overwritten.
