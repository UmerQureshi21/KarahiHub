import { useEffect, useRef, useState } from "react";
import ChatComposer from "../components/assistant/ChatComposer";
import ChatEmptyState from "../components/assistant/ChatEmptyState";
import ChatError from "../components/assistant/ChatError";
import ChatMessageBubble, { ChatThinking } from "../components/assistant/ChatMessageBubble";
import { askAssistant } from "../services/assistantService";
import { ApiError } from "../types";
import type { ChatMessage } from "../types";
import { assistantErrorMessage, validateQuestion } from "../utils/assistantErrors";

// What went wrong with the last question, and whether sending it again could help
type FailedQuestion = {
  question: string;
  message: string;
  canRetry: boolean;
};

const newId = () => crypto.randomUUID();

// "Ask the Kitchen": chat with an assistant that answers from Karahi Hub's own recipes.
// UI only for now: askAssistant() fails with 503 until the backend exists.
export default function AssistantPage() {
  const [messages, setMessages] = useState<ChatMessage[]>([]);
  const [draft, setDraft] = useState("");
  const [pending, setPending] = useState(false);
  const [failed, setFailed] = useState<FailedQuestion | null>(null);
  const bottomRef = useRef<HTMLDivElement>(null);

  // Keep the newest message, the thinking indicator or the error in view
  useEffect(() => {
    bottomRef.current?.scrollIntoView({ behavior: "smooth", block: "end" });
  }, [messages, pending, failed]);

  // Asks the question. history is the conversation BEFORE this question.
  const ask = async (question: string, history: ChatMessage[]) => {
    setFailed(null);
    setPending(true);
    try {
      const reply = await askAssistant(question, history);
      setMessages((prev) => [...prev, { id: newId(), role: "assistant", ...reply }]);
    } catch (err) {
      // An expired session can't be fixed by retrying; everything else can
      const canRetry = !(err instanceof ApiError && err.status === 401);
      setFailed({ question, message: assistantErrorMessage(err), canRetry });
    } finally {
      setPending(false);
    }
  };

  const send = () => {
    if (pending || validateQuestion(draft) !== null) return;
    const question = draft.trim();
    const history = messages;
    // The question stays on screen even if the request fails, so nothing typed is lost
    setMessages([...history, { id: newId(), role: "user", text: question }]);
    setDraft("");
    void ask(question, history);
  };

  // Resend the failed question without adding a second copy of it to the chat
  const retry = () => {
    if (!failed) return;
    void ask(failed.question, messages.slice(0, -1));
  };

  const newChat = () => {
    setMessages([]);
    setDraft("");
    setFailed(null);
  };

  return (
    <div className="bg-[var(--surface)] min-h-screen flex flex-col p-6 md:p-10 pb-0 md:pb-0">
      {/* Header */}
      <div className="flex items-start justify-between gap-4 mb-6">
        <div>
          <h1 className="fred-bold text-[28px] md:text-[34px] text-[var(--primary)]">
            Ask the Kitchen
          </h1>
          <p className="fred-light text-[15px] text-[var(--muted)] mt-1">
            Find recipes by asking in plain words.
          </p>
        </div>
        {messages.length > 0 && (
          <button
            type="button"
            onClick={newChat}
            disabled={pending}
            className="shrink-0 px-4 py-2 rounded-[10px] border border-[var(--border)] fred-med text-[14px] text-[var(--primary)] hover:border-[var(--secondary)] transition-colors disabled:opacity-40"
          >
            New chat
          </button>
        )}
      </div>

      {/* Conversation */}
      <div className="flex-1 flex flex-col gap-4 w-full max-w-[860px] mx-auto">
        {messages.length === 0 && !failed && <ChatEmptyState onPickExample={setDraft} />}
        {messages.map((m) => (
          <ChatMessageBubble key={m.id} message={m} />
        ))}
        {pending && <ChatThinking />}
        {failed && (
          <ChatError
            message={failed.message}
            onRetry={failed.canRetry ? retry : undefined}
            onDismiss={() => setFailed(null)}
          />
        )}
        <div ref={bottomRef} />
      </div>

      {/* Composer stays at the bottom of the screen while the chat scrolls */}
      <div className="sticky bottom-0 bg-[var(--surface)] pt-4 pb-6 md:pb-10 w-full max-w-[860px] mx-auto">
        <ChatComposer value={draft} onChange={setDraft} onSend={send} busy={pending} />
      </div>
    </div>
  );
}
