package ar.edu.itba.paw.model;

import java.time.LocalDateTime;
import java.util.UUID;

public class File {
    private UUID id;
    private UUID folderId;
    private String filename;
    private byte[] file;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public File() {
    }

    public File(String filename, byte[] file) {
        this.filename = filename;
        this.file = file;
    }

    public File(UUID id, UUID folderId, String filename, byte[] file, LocalDateTime createdAt,
            LocalDateTime updatedAt) {
        this.id = id;
        this.folderId = folderId;
        this.filename = filename;
        this.file = file;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getFolderId() {
        return folderId;
    }

    public void setFolderId(UUID folderId) {
        this.folderId = folderId;
    }

    public String getFilename() {
        return filename;
    }

    public void setFilename(String filename) {
        this.filename = filename;
    }

    public byte[] getFile() {
        return file;
    }

    public void setFile(byte[] file) {
        this.file = file;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
