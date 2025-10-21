package org.project.entities;

import java.util.Objects;

/**
 * Represents a report with an ID, title, creator, content, and associated KPI.
 */
public class Report {
    private int id;
    private String title;
    private Creator creator;
    private String content;
    private KPI kpi;

    /**
     * Constructs a Report with the specified ID, title, creator, content, and KPI.
     *
     * @param id the ID of the report
     * @param title the title of the report
     * @param creator the creator of the report
     * @param content the content of the report
     * @param kpi the KPI associated with the report
     */
    public Report(int id, String title, Creator creator, String content, KPI kpi) {
        this.id = id;
        this.title = title;
        this.creator = creator;
        this.content = content;
        this.kpi = kpi;
    }

    /**
     * Constructs a Report with the specified ID and title.
     *
     * @param id the ID of the report
     * @param title the title of the report
     */
    public Report(int id, String title) {
        this.id = id;
        this.title = title;
    }

    /**
     * Returns the ID of the report.
     *
     * @return the ID of the report
     */
    public int getId() {
        return id;
    }

    /**
     * Returns the title of the report.
     *
     * @return the title of the report
     */
    public String getTitle() {
        return title;
    }

    /**
     * Returns the creator of the report.
     *
     * @return the creator of the report
     */
    public Creator getCreator() {
        return creator;
    }

    /**
     * Returns the content of the report.
     *
     * @return the content of the report
     */
    public String getContent() {
        return content;
    }

    /**
     * Returns the KPI associated with the report.
     *
     * @return the KPI associated with the report
     */
    public KPI getKpi() {
        return kpi;
    }

    /**
     * Sets the ID of the report.
     *
     * @param id the new ID of the report
     */
    public void setId(int id) {
        this.id = id;
    }

    /**
     * Sets the title of the report.
     *
     * @param title the new title of the report
     */
    public void setTitle(String title) {
        this.title = title;
    }

    /**
     * Sets the creator of the report.
     *
     * @param creator the new creator of the report
     */
    public void setCreator(Creator creator) {
        this.creator = creator;
    }

    /**
     * Sets the content of the report.
     *
     * @param content the new content of the report
     */
    public void setContent(String content) {
        this.content = content;
    }

    /**
     * Sets the KPI associated with the report.
     *
     * @param kpi the new KPI associated with the report
     */
    public void setKpi(KPI kpi) {
        this.kpi = kpi;
    }

    /**
     * Returns a string representation of the report.
     *
     * @return a string representation of the report
     */
    @Override
    public String toString() {
        return String.format("Report[id=%d, title='%s', creator='%s', KPI=%s]",
                id, title, creator, kpi != null ? kpi.getName() : "None");
    }

    /**
     * Indicates whether some other object is "equal to" this one.
     *
     * @param o the reference object with which to compare
     * @return true if this object is the same as the obj argument; false otherwise
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Report report = (Report) o;
        return id == report.id && Objects.equals(title, report.title) && creator == report.creator && Objects.equals(content, report.content) && Objects.equals(kpi, report.kpi);
    }

    /**
     * Returns a hash code value for the object.
     *
     * @return a hash code value for this object
     */
    @Override
    public int hashCode() {
        return Objects.hash(id, title, creator, content, kpi);
    }
}