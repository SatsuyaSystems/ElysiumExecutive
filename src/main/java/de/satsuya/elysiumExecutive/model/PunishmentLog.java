package de.satsuya.elysiumExecutive.model;

import java.time.LocalDateTime;

/**
 * Represents a punishment record in the database.
 * This can be a ban, temporary ban, or warning.
 */
public class PunishmentLog {

    private String id;
    private String targetPlayerUUID;
    private String targetPlayerName;
    private String punisherUUID;
    private String punisherName;
    private PunishmentType type;
    private String reason;
    private LocalDateTime createdAt;
    private LocalDateTime expiresAt; // Null for permanent or warnings
    private boolean active;
    private String appealReason;
    private boolean appealed;

    public PunishmentLog() {
    }

    public PunishmentLog(String targetPlayerUUID, String targetPlayerName,
                        String punisherUUID, String punisherName,
                        PunishmentType type, String reason) {
        this.targetPlayerUUID = targetPlayerUUID;
        this.targetPlayerName = targetPlayerName;
        this.punisherUUID = punisherUUID;
        this.punisherName = punisherName;
        this.type = type;
        this.reason = reason;
        this.createdAt = LocalDateTime.now();
        this.active = true;
        this.appealed = false;
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTargetPlayerUUID() {
        return targetPlayerUUID;
    }

    public void setTargetPlayerUUID(String targetPlayerUUID) {
        this.targetPlayerUUID = targetPlayerUUID;
    }

    public String getTargetPlayerName() {
        return targetPlayerName;
    }

    public void setTargetPlayerName(String targetPlayerName) {
        this.targetPlayerName = targetPlayerName;
    }

    public String getPunisherUUID() {
        return punisherUUID;
    }

    public void setPunisherUUID(String punisherUUID) {
        this.punisherUUID = punisherUUID;
    }

    public String getPunisherName() {
        return punisherName;
    }

    public void setPunisherName(String punisherName) {
        this.punisherName = punisherName;
    }

    public PunishmentType getType() {
        return type;
    }

    public void setType(PunishmentType type) {
        this.type = type;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(LocalDateTime expiresAt) {
        this.expiresAt = expiresAt;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public String getAppealReason() {
        return appealReason;
    }

    public void setAppealReason(String appealReason) {
        this.appealReason = appealReason;
    }

    public boolean isAppealed() {
        return appealed;
    }

    public void setAppealed(boolean appealed) {
        this.appealed = appealed;
    }

    /**
     * Enum representing different types of punishments
     */
    public enum PunishmentType {
        BAN,
        TEMPBAN,
        WARNING
    }
}

