import { IconCookingPot } from "../icons";

// Example questions that show what the assistant is good at (things Search's filters can't do)
const EXAMPLE_QUESTIONS = [
  "What can I make with chicken and spinach in under 45 minutes?",
  "A vegetarian main course that serves 6",
  "Something like Nihari but quicker",
  "Which desserts are rated highest?",
];

type ChatEmptyStateProps = {
  // Puts the example in the text box so the user can edit it before sending
  onPickExample: (question: string) => void;
};

// Shown before the first message of a chat
export default function ChatEmptyState({ onPickExample }: ChatEmptyStateProps) {
  return (
    <div className="flex flex-col items-center justify-center py-12 text-center">
      {/* Brand-green pot in a soft tinted circle, matching the app's line icons */}
      <span className="w-[64px] h-[64px] mb-4 rounded-full bg-[var(--secondary)]/10 flex items-center justify-center">
        <IconCookingPot className="w-[30px] h-[30px] text-[var(--secondary)]" />
      </span>
      <h2 className="fred-bold text-[20px] text-[var(--primary)] mb-2">What are you in the mood for?</h2>
      <p className="fred-light text-[15px] text-[var(--muted)] max-w-[420px] mb-6">
        Ask in your own words. Answers only use recipes shared on Karahi Hub, with links to each one.
      </p>
      <div className="flex flex-col sm:flex-row sm:flex-wrap justify-center gap-2 w-full max-w-[640px]">
        {EXAMPLE_QUESTIONS.map((q) => (
          <button
            key={q}
            type="button"
            onClick={() => onPickExample(q)}
            className="px-4 py-2 rounded-full border border-[var(--border)] bg-[var(--surface)] fred-med text-[13px] text-[var(--primary)] hover:border-[var(--secondary)] hover:text-[var(--secondary)] transition-colors"
          >
            {q}
          </button>
        ))}
      </div>
    </div>
  );
}
