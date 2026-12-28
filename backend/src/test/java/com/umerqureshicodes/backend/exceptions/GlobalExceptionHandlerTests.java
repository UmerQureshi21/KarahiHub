package com.umerqureshicodes.backend.exceptions;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.http.ResponseEntity;

@ExtendWith(OutputCaptureExtension.class)
class GlobalExceptionHandlerTests {

    @Test
    void unexpected_error_is_logged_but_hidden_from_client(CapturedOutput output) {
        ResponseEntity<ErrorResponse> response =
                new GlobalExceptionHandler()
                        .handleUnexpected(new IllegalStateException("db password wrong"));

        assertThat(response.getStatusCode().value()).isEqualTo(500);
        assertThat(response.getBody().message()).doesNotContain("db password");
        assertThat(output).contains("Unhandled exception").contains("db password wrong");
    }
}
