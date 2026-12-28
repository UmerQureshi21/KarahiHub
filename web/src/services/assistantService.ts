import { ApiError } from "../types";
import type { ChatMessage } from "../types";

// Reply from the recipe assistant: the answer text plus the recipes it was based on
export type AssistantReply = Pick<ChatMessage, "text" | "sources">;

// Asks the recipe assistant a question, given the conversation so far.
//
// There is no backend for this yet, so it always fails with a 503 and the UI shows
// the "not available yet" message. When the endpoint exists, replace the body with:
//   return (await api.post<AssistantReply>("/assistant/chat", { question, history })).data;
// (api from ./apiClient already adds the token, refreshes it, and converts errors to ApiError.)
export const askAssistant = async (
  question: string,
  history: ChatMessage[],
): Promise<AssistantReply> => {
  void question;
  void history;
  throw new ApiError({
    status: 503,
    message: "The recipe assistant isn't available yet",
  });
};
