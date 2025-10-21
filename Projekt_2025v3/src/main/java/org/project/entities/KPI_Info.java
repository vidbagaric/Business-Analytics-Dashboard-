package org.project.entities;

import java.time.LocalDate;

/**
 * Abstract class representing basic information about a Key Performance Indicator (KPI).
 */
public abstract class KPI_Info {
    private final int id;
    private final String name;
    private final LocalDate creationDate;

    /**
     * Constructs a KPI_Info instance with the specified ID, name, and creation date.
     *
     * @param id the ID of the KPI
     * @param name the name of the KPI
     * @param creationDate the creation date of the KPI
     */
    public KPI_Info(int id, String name, LocalDate creationDate) {
        this.id = id;
        this.name = name;
        this.creationDate = creationDate;
    }

    /**
     * Returns the ID of the KPI.
     *
     * @return the ID of the KPI
     */
    public int getId() {
        return id;
    }

    /**
     * Returns the name of the KPI.
     *
     * @return the name of the KPI
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the creation date of the KPI.
     *
     * @return the creation date of the KPI
     */
    public LocalDate getCreationDate() {
        return creationDate;
    }

    /**
     * Returns a string representation of the KPI_Info.
     *
     * @return a string representation of the KPI_Info
     */
    @Override
    public String toString() {
        return String.format("%s[id=%d, name='%s', creationDate=%s]",
                getClass().getSimpleName(), id, name, creationDate);
    }
}