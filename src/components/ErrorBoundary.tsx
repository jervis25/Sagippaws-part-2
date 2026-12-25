import React from 'react';
import { AlertTriangle, RotateCcw } from 'lucide-react';

interface State {
  hasError: boolean;
  message: string;
}

export class ErrorBoundary extends React.Component<{ children: React.ReactNode }, State> {
  state: State = { hasError: false, message: '' };

  static getDerivedStateFromError(error: Error): State {
    let message = error.message || 'An unexpected error occurred.';
    try {
      const parsed = JSON.parse(message) as { error?: string };
      if (parsed.error) message = parsed.error;
    } catch {
      // Keep raw message if not JSON
    }
    return { hasError: true, message };
  }

  componentDidCatch(error: Error): void {
    console.error('SagipPaws ErrorBoundary:', error);
  }

  render() {
    if (!this.state.hasError) return this.props.children;
    return (
      <div className="flex min-h-[100dvh] items-center justify-center bg-[var(--sagip-bg)] p-6 text-[var(--sagip-on-bg)]">
        <div className="w-full max-w-md rounded-3xl border border-[var(--sagip-outline-variant)] bg-[var(--sagip-surface-card)] p-6 text-center shadow-sm">
          <div className="mx-auto mb-4 flex h-12 w-12 items-center justify-center rounded-2xl bg-[var(--sagip-error-container)] text-[var(--sagip-error)]">
            <AlertTriangle className="h-6 w-6" />
          </div>
          <h1 className="font-display text-xl font-bold">Something went wrong</h1>
          <p className="mt-2 text-sm text-[var(--sagip-muted)]">{this.state.message}</p>
          <button
            type="button"
            onClick={() => window.location.reload()}
            className="mt-5 inline-flex min-h-11 items-center gap-2 rounded-2xl bg-[var(--sagip-primary)] px-5 py-2.5 text-sm font-semibold text-[var(--sagip-on-primary)]"
          >
            <RotateCcw className="h-4 w-4" />
            Reload SagipPaws
          </button>
        </div>
      </div>
    );
  }
}
