import { Link } from "react-router-dom";
import type { ChatMessage } from "../../types";

type ChatMessageBubbleProps = {
  message: ChatMessage;
};

// One chat message. The user's questions sit on the right, the assistant's answers on the left.
// Answers list the recipes they came from as links, so every suggestion can be opened.
export default function ChatMessageBubble({ message }: ChatMessageBubbleProps) {
  const isUser = message.role === "user";

  return (
    <div className={`flex ${isUser ? "justify-end" : "justify-start"}`}>
      <div
        className={`max-w-[85%] md:max-w-[70%] rounded-[16px] px-4 py-3 ${
          isUser
            ? "bg-[var(--secondary)] text-[var(--on-secondary)] rounded-br-[4px]"
            : "bg-[var(--accent)] text-[var(--primary)] rounded-bl-[4px]"
        }`}
      >
        {/* whitespace-pre-wrap keeps the line breaks people type; text is never rendered as HTML */}
        <p className="fred-light text-[15px] whitespace-pre-wrap break-words">{message.text}</p>

        {!isUser && message.sources && message.sources.length > 0 && (
          <div className="mt-3 pt-3 border-t border-[var(--border)]">
            <p className="fred-med text-[12px] text-[var(--muted)] mb-2">Based on these recipes</p>
            <div className="flex flex-wrap gap-2">
              {message.sources.map((source) => (
                <Link
                  key={source.recipeId}
                  to={`/app/recipes/${source.recipeId}`}
                  className="px-3 py-1 rounded-full bg-[var(--surface)] border border-[var(--border)] fred-med text-[13px] text-[var(--secondary)] hover:border-[var(--secondary)] transition-colors"
                >
                  {source.title}
                </Link>
              ))}
            </div>
          </div>
        )}
      </div>
    </div>
  );
}

// Shown on the assistant's side while a reply is on its way
export function ChatThinking() {
  return (
    <div className="flex justify-start" role="status" aria-live="polite">
      <div className="flex items-center gap-2 rounded-[16px] rounded-bl-[4px] bg-[var(--accent)] px-4 py-3">
        <span className="w-4 h-4 border-2 border-[var(--border)] border-t-[var(--secondary)] rounded-full animate-spin" />
        <span className="fred-med text-[14px] text-[var(--muted)]">Looking through the recipes…</span>
      </div>
    </div>
  );
}
