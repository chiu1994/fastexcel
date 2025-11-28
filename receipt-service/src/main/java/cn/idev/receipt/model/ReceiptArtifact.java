package cn.idev.receipt.model;

import java.time.Instant;

public class ReceiptArtifact {

    private final String fileName;
    private final String absolutePath;
    private final long fileSize;
    private final String mediaType;
    private final Instant createdAt;

    public ReceiptArtifact(String fileName, String absolutePath, long fileSize, String mediaType, Instant createdAt) {
        this.fileName = fileName;
        this.absolutePath = absolutePath;
        this.fileSize = fileSize;
        this.mediaType = mediaType;
        this.createdAt = createdAt == null ? Instant.now() : createdAt;
    }

    public String getFileName() {
        return fileName;
    }

    public String getAbsolutePath() {
        return absolutePath;
    }

    public long getFileSize() {
        return fileSize;
    }

    public String getMediaType() {
        return mediaType;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
