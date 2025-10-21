package org.project.entities;

import org.project.Main;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Represents a change made by a creator at a specific time.
 * Implements the Changes interface and is serializable.
 */
public class Change implements Changes, Serializable {
    private static final long serialVersionUID = -6369469979764338908L;

    private Creator creator;
    private String changed;
    private LocalDateTime time;

    /**
     * Constructs a Change with the specified creator, change description, and time.
     *
     * @param creator the creator of the change
     * @param changed the description of the change
     * @param time the time the change was made
     */
    public Change(Creator creator, String changed, LocalDateTime time) {
        if (creator == null) this.creator = Main.getCurrentUser();
        else this.creator = creator;
        this.changed = changed;
        this.time = time;
    }

    /**
     * Default constructor for Change.
     */
    public Change() {
    }

    /**
     * Serializes the change with the specified creator, time, and change description.
     *
     * @param creator the creator of the change
     * @param time the time the change was made
     * @param change the description of the change
     */
    @Override
    public synchronized void serialize(Creator creator, LocalDateTime time, String change) {
        this.creator = creator;
        this.time = time;
        this.changed = change;
        Changes.super.serialize(creator, time, change);
    }

    /**
     * Returns the creator of the change.
     *
     * @return the creator of the change
     */
    public synchronized Creator getCreator() {
        return creator;
    }

    /**
     * Sets the creator of the change.
     *
     * @param creator the creator of the change
     */
    public synchronized void setCreator(Creator creator) {
        this.creator = creator;
    }

    /**
     * Returns the description of the change.
     *
     * @return the description of the change
     */
    public synchronized String getChange() {
        return changed;
    }

    /**
     * Returns the time the change was made.
     *
     * @return the time the change was made
     */
    public synchronized LocalDateTime getTime() {
        return time;
    }

    /**
     * Returns the last change made as a formatted string.
     *
     * @return the last change made
     */
    public synchronized String getLastChange() {
        if (creator == null || changed == null || time == null) {
            return "No changes recorded.";
        }
        return "Creator: " + creator + ", Change: " + changed + ", Time: " + time;
    }
}