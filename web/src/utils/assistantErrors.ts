import { ApiError } from "../types";

// Longest question the assistant accepts (keeps prompts, and AI cost, small)
export const MAX_QUESTION_LENGTH = 500;

// Why a question can't be sent yet, or null if it's fine.
// Checked in the browser before sending, so the user gets instant feedback.
export const validateQuestion = (question: string): string | null => {
  if (question.trim().length === 0) {
    return "Type a question first.";
  }
  if (question.length > MAX_QUESTION_LENGTH) {
    return `Questions can be up to ${MAX_QUESTION_LENGTH} characters. Yours is ${question.length}.`;
  }
  return null;
};

// Turns any failure from askAssistant into a clear message for the user.
// isOnline is a parameter (defaulting to the browser's status) so tests can set it.
export const assistantErrorMessage = (
  error: unknown,
  isOnline: boolean = navigator.onLine,
): string => {
  if (!isOnline) {
    return "You're offline. Check your connection and try again.";
  }
  if (error instanceof ApiError) {
    switch (error.status) {
      case 400:
        // The backend explains what was wrong with the question (e.g. too long)
        return error.message;
      case 401:
        return "Your session has expired. Please log in again.";
      case 429:
        return "You're asking too quickly. Wait a moment and try again.";
      case 503:
        return "The recipe assistant isn't available yet. Try Search to find recipes in the meantime.";
    }
  }
  return "Something went wrong on our side. Your question wasn't lost — try sending it again.";
};
