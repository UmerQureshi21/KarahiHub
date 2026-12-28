package com.umerqureshicodes.backend.s3;

import java.util.Optional;

// The image formats we accept, recognised by their "magic bytes" (the first bytes of the file).
public enum ImageType {
    JPEG("jpg", "image/jpeg"),
    PNG("png", "image/png"),
    WEBP("webp", "image/webp");

    final String extension;
    final String contentType;

    ImageType(String extension, String contentType) {
        this.extension = extension;
        this.contentType = contentType;
    }

    // head = the first bytes of the file, read = how many of them are real
    static Optional<ImageType> detect(byte[] head, int read) {
        if (read >= 3 && startsWith(head, 0xFF, 0xD8, 0xFF)) return Optional.of(JPEG);
        if (read >= 8 && startsWith(head, 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A))
            return Optional.of(PNG);
        // WebP = "RIFF" + 4 size bytes + "WEBP"
        if (read >= 12
                && startsWith(head, 'R', 'I', 'F', 'F')
                && head[8] == 'W'
                && head[9] == 'E'
                && head[10] == 'B'
                && head[11] == 'P') {
            return Optional.of(WEBP);
        }
        return Optional.empty();
    }

    private static boolean startsWith(byte[] head, int... expected) {
        for (int i = 0; i < expected.length; i++) {
            if ((head[i] & 0xFF) != expected[i]) return false;
        }
        return true;
    }
}
