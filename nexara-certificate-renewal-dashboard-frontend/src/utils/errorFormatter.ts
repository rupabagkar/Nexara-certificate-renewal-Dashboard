/**
 * Error Formatter Utilities
 * Converts technical errors into user-friendly messages
 */

export interface APIError {
  message: string;
  status?: number;
  code?: string;
  details?: unknown;
}

/** What the formatters read of a thrown value: an HTTP client error (Axios-like), a Zod error, or an Error. */
interface ErrorLike {
  name?: string;
  message?: string;
  code?: string;
  request?: unknown;
  response?: { status?: number; data?: { message?: string; code?: string; errors?: Record<string, unknown> } };
  errors?: { path: (string | number)[]; message: string }[];
  issues?: { path: PropertyKey[]; message: string }[];
}

const asErrorLike = (error: unknown): ErrorLike =>
  error !== null && typeof error === 'object' ? (error as ErrorLike) : { message: String(error ?? '') };

/**
 * Format API errors into user-friendly messages
 */
export function formatAPIError(error: unknown): string {
  const e = asErrorLike(error);
  // Handle Axios errors
  if (e.response) {
    const status = e.response.status;
    const data = e.response.data;

    // Custom error message from API
    if (data?.message) {
      return data.message;
    }

    // HTTP status-based messages
    switch (status) {
      case 400:
        return 'Invalid request. Please check your input.';
      case 401:
        return 'You need to log in to access this resource.';
      case 403:
        return 'You don\'t have permission to access this resource.';
      case 404:
        return 'The requested resource was not found.';
      case 409:
        return 'This resource already exists or conflicts with existing data.';
      case 422:
        return 'Validation failed. Please check your input.';
      case 429:
        return 'Too many requests. Please try again later.';
      case 500:
        return 'Server error. Please try again later.';
      case 503:
        return 'Service temporarily unavailable. Please try again later.';
      default:
        return `Request failed with status ${status}`;
    }
  }

  // Handle network errors
  if (e.request) {
    return 'Network error. Please check your internet connection.';
  }

  // Handle validation errors (Zod, etc.)
  // zod 4 lists them as issues (zod 3 also as errors)
  const zodIssues = e.issues ?? e.errors;
  if (e.name === 'ZodError' && zodIssues?.length) {
    const firstError = zodIssues[0];
    return `${firstError.path.map(String).join('.')}: ${firstError.message}`;
  }

  // Generic error message
  return e.message || 'An unexpected error occurred. Please try again.';
}

/**
 * Format validation errors into field-specific messages
 */
export function formatValidationErrors(error: unknown): Record<string, string> {
  const e = asErrorLike(error);
  const errors: Record<string, string> = {};

  const zodIssues = e.issues ?? e.errors;
  if (e.name === 'ZodError' && zodIssues) {
    zodIssues.forEach((err) => {
      const field = err.path.map(String).join('.');
      errors[field] = err.message;
    });
  } else if (e.response?.data?.errors) {
    // Handle API validation errors
    Object.entries(e.response.data.errors).forEach(([field, messages]) => {
      errors[field] = Array.isArray(messages) ? String(messages[0]) : String(messages);
    });
  }

  return errors;
}

/**
 * Check if error is a network error
 */
export function isNetworkError(error: unknown): boolean {
  const e = asErrorLike(error);
  return !e.response && !!e.request;
}

/**
 * Check if error is an authentication error
 */
export function isAuthError(error: unknown): boolean {
  return asErrorLike(error).response?.status === 401;
}

/**
 * Check if error is a permission error
 */
export function isPermissionError(error: unknown): boolean {
  return asErrorLike(error).response?.status === 403;
}

/**
 * Extract error code from error object
 */
export function getErrorCode(error: unknown): string | undefined {
  const e = asErrorLike(error);
  return e.response?.data?.code || e.code;
}

/**
 * Log error to console (development) or service (production)
 */
export function logError(error: Error, context?: Record<string, unknown>): void {
  if (import.meta.env.DEV) {
    console.error('Error:', error, 'Context:', context);
  } else {
    // Send to error tracking service (Sentry, LogRocket, etc.)
    if (typeof window !== 'undefined' && window.Sentry) {
      window.Sentry.captureException(error, {
        extra: context
      });
    }
  }
}
