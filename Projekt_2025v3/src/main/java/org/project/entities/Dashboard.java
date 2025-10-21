package org.project.entities;

import java.util.Objects;

/**
 * Represents a dashboard with an ID, creator, KPI, report, and notification.
 */
public class Dashboard {
    private int id;
    private Creator creator;
    private KPI kpi;
    private Report report;
    private Notification notification;

    /**
     * Constructs a Dashboard with the specified ID, creator, KPI, report, and notification.
     *
     * @param id the ID of the dashboard
     * @param creator the creator of the dashboard
     * @param kpi the KPI associated with the dashboard
     * @param report the report associated with the dashboard
     * @param notification the notification associated with the dashboard
     * @throws NullPointerException if any of the parameters are null
     */
    public Dashboard(int id, Creator creator, KPI kpi, Report report, Notification notification) {
        this.id = id;
        this.creator = Objects.requireNonNull(creator, "Creator cannot be null");
        this.kpi = Objects.requireNonNull(kpi, "KPI cannot be null");
        this.report = Objects.requireNonNull(report, "Report cannot be null");
        this.notification = Objects.requireNonNull(notification, "Notification cannot be null");
    }

    /**
     * Returns the ID of the dashboard.
     *
     * @return the ID of the dashboard
     */
    public int getId() {
        return id;
    }

    /**
     * Sets the ID of the dashboard.
     *
     * @param id the new ID of the dashboard
     */
    public void setId(int id) {
        this.id = id;
    }

    /**
     * Returns the creator of the dashboard.
     *
     * @return the creator of the dashboard
     */
    public Creator getCreator() {
        return creator;
    }

    /**
     * Sets the creator of the dashboard.
     *
     * @param creator the new creator of the dashboard
     */
    public void setCreator(Creator creator) {
        this.creator = creator;
    }

    /**
     * Returns the KPI associated with the dashboard.
     *
     * @return the KPI associated with the dashboard
     */
    public KPI getKpi() {
        return kpi;
    }

    /**
     * Sets the KPI associated with the dashboard.
     *
     * @param kpi the new KPI associated with the dashboard
     */
    public void setKpi(KPI kpi) {
        this.kpi = kpi;
    }

    /**
     * Returns the report associated with the dashboard.
     *
     * @return the report associated with the dashboard
     */
    public Report getReport() {
        return report;
    }

    /**
     * Sets the report associated with the dashboard.
     *
     * @param report the new report associated with the dashboard
     */
    public void setReport(Report report) {
        this.report = report;
    }

    /**
     * Returns the notification associated with the dashboard.
     *
     * @return the notification associated with the dashboard
     */
    public Notification getNotification() {
        return notification;
    }

    /**
     * Sets the notification associated with the dashboard.
     *
     * @param notification the new notification associated with the dashboard
     */
    public void setNotification(Notification notification) {
        this.notification = notification;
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
        Dashboard dashboard = (Dashboard) o;
        return id == dashboard.id && creator == dashboard.creator && Objects.equals(kpi, dashboard.kpi) && Objects.equals(report, dashboard.report) && Objects.equals(notification, dashboard.notification);
    }

    /**
     * Returns a hash code value for the object.
     *
     * @return a hash code value for this object
     */
    @Override
    public int hashCode() {
        return Objects.hash(id, creator, kpi, report, notification);
    }
}