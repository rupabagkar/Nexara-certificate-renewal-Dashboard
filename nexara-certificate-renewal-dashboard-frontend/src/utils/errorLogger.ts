/**
 * Error Logger Utility
 * Centralized error logging with Sentry integration
 */

export interface LogContext {
  userId?: string;
  userEmail?: string;
  route?: string;
  action?: string;
  [key: string]: unknown;
}

/**
 * Initialize error logging service (call in app initialization)
 */
export function initErrorLogging(dsn?: string): void {
  if (import.meta.env.PROD && dsn) {
    // Initialize Sentry or other error tracking service
    if (typeof window !== 'undefined') {
      // Client-side initialization
      console.log('Error logging initialized (client)');
      // Example: Sentry.init({ dsn });
    }
  }
}

/**
 * Log error with context
 */
export function logError(error: Error, context?: LogContext): void {
  const errorData = {
    message: error.message,
    stack: error.stack,
    name: error.name,
    timestamp: new Date().toISOString(),
    context
  };

  if (import.meta.env.DEV) {
    console.error('🔴 Error:', errorData);
  } else {
    // Send to error tracking service
    if (typeof window !== 'undefined' && window.Sentry) {
      window.Sentry.captureException(error, {
        extra: context
      });
    }
  }
}

/**
 * Log warning
 */
export function logWarning(message: string, context?: LogContext): void {
  const warningData = {
    message,
    timestamp: new Date().toISOString(),
    context
  };

  if (import.meta.env.DEV) {
    console.warn('🟡 Warning:', warningData);
  } else {
    if (typeof window !== 'undefined' && window.Sentry) {
      window.Sentry.captureMessage(message, {
        level: 'warning',
        extra: context
      });
    }
  }
}

/**
 * Set user context for error tracking
 */
export function setUserContext(userId: string, email?: string): void {
  if (typeof window !== 'undefined' && window.Sentry) {
    window.Sentry.setUser({
      id: userId,
      email
    });
  }
}

/**
 * Clear user context (on logout)
 */
export function clearUserContext(): void {
  if (typeof window !== 'undefined' && window.Sentry) {
    window.Sentry.setUser(null);
  }
}
