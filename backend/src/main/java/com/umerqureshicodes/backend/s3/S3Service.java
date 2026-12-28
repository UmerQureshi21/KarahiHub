package com.umerqureshicodes.backend.s3;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.time.Duration;
import java.util.UUID;

@Service
public class S3Service {

    private final S3Client s3Client;
    private final S3Presigner s3Presigner;

    @Value("${aws.s3.bucket-name}")
    private String bucketName;

    public S3Service(S3Client s3Client, S3Presigner s3Presigner) {
        this.s3Client = s3Client;
        this.s3Presigner = s3Presigner;
    }

    // Uploads an image to S3 under "recipes/{uuid}.{ext}" and returns the S3 key
    // (store it in RecipeImage so you can generate URLs or delete later).
    // The type is detected from the file's bytes, never trusted from the client's
    // Content-Type or filename, so an HTML/script file can't be stored as an "image".
    public String uploadFile(MultipartFile file) {
        ImageType type = requireImage(file);
        String key = "recipes/" + UUID.randomUUID() + "." + type.extension;

        PutObjectRequest putRequest = PutObjectRequest.builder()
                .bucket(bucketName)
                .key(key)
                .contentType(type.contentType)
                .build();

        // Stream to S3 instead of file.getBytes(), so big uploads don't sit in the JVM heap
        try (InputStream in = file.getInputStream()) {
            s3Client.putObject(putRequest, RequestBody.fromInputStream(in, file.getSize()));
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to upload file to S3", e);
        }

        return key;
    }

    // Throws IllegalArgumentException (-> 400) unless the file is a JPEG, PNG or WebP.
    // Call this on every file BEFORE uploading any, so a bad 3rd file doesn't leave 2 orphans in S3.
    public ImageType requireImage(MultipartFile file) {
        byte[] head = new byte[12];
        int read;
        try (InputStream in = file.getInputStream()) {
            read = in.readNBytes(head, 0, head.length);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read uploaded file", e);
        }
        return ImageType.detect(head, read)
                .orElseThrow(() -> new IllegalArgumentException("Only JPEG, PNG or WebP images are allowed"));
    }

    // Deletes a file from S3 by its key — call this when a recipe or image is removed
    public void deleteFile(String key) {
        DeleteObjectRequest deleteRequest = DeleteObjectRequest.builder()
                .bucket(bucketName)
                .key(key)
                .build();

        s3Client.deleteObject(deleteRequest);
    }

    // Generates a temporary presigned URL (valid for 1 hour) that lets the frontend
    // fetch a private S3 image without needing AWS credentials
    public String generatePresignedUrl(String key) {
        GetObjectRequest getRequest = GetObjectRequest.builder()
                .bucket(bucketName)
                .key(key)
                .build();

        GetObjectPresignRequest presignRequest = GetObjectPresignRequest.builder()
                .getObjectRequest(getRequest)
                .signatureDuration(Duration.ofHours(1))
                .build();

        return s3Presigner.presignGetObject(presignRequest).url().toString();
    }
}
