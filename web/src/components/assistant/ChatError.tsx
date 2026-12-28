type ChatErrorProps = {
  message: string;
  // Resends the question that failed; left out when retrying can't help
  onRetry?: () => void;
  onDismiss: () => void;
};

// Red banner for a failed question, in the same style as the app's other error states.
// role="alert" makes screen readers announce it as soon as it appears.
export default function ChatError({ message, onRetry, onDismiss }: ChatErrorProps) {
  return (
    <div
      role="alert"
      className="flex flex-col sm:flex-row sm:items-center gap-3 bg-red-500/10 border border-red-500/30 rounded-[12px] px-5 py-4"
    >
      <p className="fred-med text-[14px] text-red-500 flex-1">{message}</p>
      <div className="flex gap-2">
        {onRetry && (
          <button
            type="button"
            onClick={onRetry}
            className="px-4 py-2 rounded-[10px] bg-red-500 text-white fred-bold text-[13px] hover:opacity-90 transition-opacity"
          >
            Retry
          </button>
        )}
        <button
          type="button"
          onClick={onDismiss}
          className="px-4 py-2 rounded-[10px] border border-red-500/40 text-red-500 fred-med text-[13px] hover:bg-red-500/10 transition-colors"
        >
          Dismiss
        </button>
      </div>
    </div>
  );
}
