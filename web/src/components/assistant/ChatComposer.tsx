import type { FormEvent, KeyboardEvent } from "react";
import { MAX_QUESTION_LENGTH, validateQuestion } from "../../utils/assistantErrors";

type ChatComposerProps = {
  value: string;
  onChange: (value: string) => void;
  onSend: () => void;
  // true while waiting for a reply, so the same question can't be sent twice
  busy: boolean;
};

// Counter turns amber in the last 10% before the limit, red past it
const WARN_AT = Math.floor(MAX_QUESTION_LENGTH * 0.9);

// Text box + send button. Enter sends, Shift+Enter adds a new line.
export default function ChatComposer({ value, onChange, onSend, busy }: ChatComposerProps) {
  const problem = validateQuestion(value);
  // An empty box just disables Send; only explain problems the user can act on (too long)
  const visibleProblem = value.trim().length > 0 ? problem : null;
  const canSend = !busy && problem === null;

  const submit = (e?: FormEvent) => {
    e?.preventDefault();
    if (canSend) onSend();
  };

  const handleKeyDown = (e: KeyboardEvent<HTMLTextAreaElement>) => {
    if (e.key === "Enter" && !e.shiftKey) submit(e);
  };

  const counterColour =
    value.length > MAX_QUESTION_LENGTH
      ? "text-red-500"
      : value.length >= WARN_AT
        ? "text-[var(--star)]"
        : "text-[var(--muted)]";

  return (
    <form onSubmit={submit} className="flex flex-col gap-2">
      <div className="flex items-end gap-3 bg-[var(--accent)] border border-[var(--border)] rounded-[16px] p-3 focus-within:border-[var(--secondary)] transition-colors">
        <label htmlFor="assistant-question" className="sr-only">
          Ask about recipes
        </label>
        <textarea
          id="assistant-question"
          value={value}
          onChange={(e) => onChange(e.target.value)}
          onKeyDown={handleKeyDown}
          rows={2}
          placeholder="e.g. What can I cook with chicken and spinach in under 45 minutes?"
          aria-invalid={visibleProblem !== null}
          aria-describedby="assistant-question-help"
          className="flex-1 resize-none bg-transparent outline-none fred-light text-[15px] text-[var(--primary)] placeholder:text-[var(--muted)]"
        />
        <button
          type="submit"
          disabled={!canSend}
          className="px-5 py-2.5 rounded-[10px] bg-[var(--secondary)] text-[var(--on-secondary)] fred-bold text-[14px] hover:opacity-90 transition-opacity disabled:opacity-40 disabled:cursor-not-allowed"
        >
          {busy ? "Sending…" : "Send"}
        </button>
      </div>
      <div id="assistant-question-help" className="flex justify-between gap-3 px-1">
        <p className="fred-med text-[13px] text-red-500">{visibleProblem}</p>
        <p className={`fred-med text-[12px] shrink-0 ${counterColour}`}>
          {value.length}/{MAX_QUESTION_LENGTH}
        </p>
      </div>
    </form>
  );
}
