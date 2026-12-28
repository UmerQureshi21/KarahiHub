package com.umerqureshicodes.backend.s3;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.mock.web.MockMultipartFile;

import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;

// Uploads must be real images (checked by bytes), stored under a key we choose.
class S3ServiceTests {

    private static final byte[] PNG_BYTES = {
        (byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A, 0, 0, 0, 0
    };

    @Test
    void png_is_uploaded_with_detected_type_and_safe_key() {
        S3Client s3 = mock(S3Client.class);
        S3Service service = new S3Service(s3, mock(S3Presigner.class));
        // Client lies about the name and type: we must ignore both
        MockMultipartFile file =
                new MockMultipartFile("images", "../../evil.html", "text/html", PNG_BYTES);

        String key = service.uploadFile(file);

        ArgumentCaptor<PutObjectRequest> request = ArgumentCaptor.forClass(PutObjectRequest.class);
        verify(s3).putObject(request.capture(), any(RequestBody.class));
        assertThat(key).startsWith("recipes/").endsWith(".png").doesNotContain("evil");
        assertThat(request.getValue().contentType()).isEqualTo("image/png");
    }

    @Test
    void html_disguised_as_jpeg_is_rejected_and_not_uploaded() {
        S3Client s3 = mock(S3Client.class);
        S3Service service = new S3Service(s3, mock(S3Presigner.class));
        MockMultipartFile file =
                new MockMultipartFile(
                        "images", "cat.jpg", "image/jpeg", "<html><script>".getBytes());

        assertThatThrownBy(() -> service.uploadFile(file))
                .isInstanceOf(IllegalArgumentException.class);
        verify(s3, never()).putObject(any(PutObjectRequest.class), any(RequestBody.class));
    }

    @Test
    void empty_file_is_rejected() {
        S3Service service = new S3Service(mock(S3Client.class), mock(S3Presigner.class));
        MockMultipartFile file = new MockMultipartFile("images", new byte[0]);

        assertThatThrownBy(() -> service.requireImage(file))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
