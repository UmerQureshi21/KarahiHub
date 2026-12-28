import { describe, expect, it } from "vitest";
import { ApiError } from "../types";
import { askAssistant } from "../services/assistantService";
import {
  MAX_QUESTION_LENGTH,
  assistantErrorMessage,
  validateQuestion,
} from "./assistantErrors";

const apiError = (status: number, message = "server message") =>
  new ApiError({ status, message });

describe("assistantErrorMessage", () => {
  it("offline wins over any error", () => {
    expect(assistantErrorMessage(apiError(503), false)).toBe(
      "You're offline. Check your connection and try again.",
    );
  });

  it("503 says the assistant isn't available yet", () => {
    expect(assistantErrorMessage(apiError(503), true)).toContain(
      "isn't available yet",
    );
  });

  it("429 asks the user to slow down", () => {
    expect(assistantErrorMessage(apiError(429), true)).toBe(
      "You're asking too quickly. Wait a moment and try again.",
    );
  });

  it("401 says the session expired", () => {
    expect(assistantErrorMessage(apiError(401), true)).toBe(
      "Your session has expired. Please log in again.",
    );
  });

  it("400 passes the server's explanation through", () => {
    expect(assistantErrorMessage(apiError(400, "Question is too long"), true)).toBe(
      "Question is too long",
    );
  });

  it("500 gives a generic retry message", () => {
    expect(assistantErrorMessage(apiError(500), true)).toContain("try sending it again");
  });

  it("a non-API error gives the generic retry message", () => {
    expect(assistantErrorMessage(new TypeError("boom"), true)).toContain(
      "try sending it again",
    );
  });
});

describe("validateQuestion", () => {
  it("empty or blank question is refused", () => {
    expect(validateQuestion("   ")).toBe("Type a question first.");
  });

  it("question over the limit is refused with its length", () => {
    const tooLong = "a".repeat(MAX_QUESTION_LENGTH + 1);
    expect(validateQuestion(tooLong)).toContain(`${MAX_QUESTION_LENGTH + 1}`);
  });

  it("question at the limit is accepted", () => {
    expect(validateQuestion("a".repeat(MAX_QUESTION_LENGTH))).toBeNull();
  });
});

describe("askAssistant", () => {
  it("fails with 503 until a backend exists", async () => {
    await expect(askAssistant("Quick chicken dinner?", [])).rejects.toMatchObject({
      status: 503,
    });
  });
});
