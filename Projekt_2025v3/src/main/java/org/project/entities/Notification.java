package org.project.entities;

import java.util.Objects;

/**
 * Represents a notification with an ID, title, report, priority, notification type, and address.
 *
 * @param <A> the type of the street name in the address
 */
public class Notification<A> {
    private final int id;
    private final String title;
    private final Report report;
    private final Priority priority;
    private final NotificationType notificationType;
    private final Address<A, Integer> address;

    /**
     * Constructs a Notification with the specified ID, title, report, priority, notification type, and address.
     *
     * @param id the ID of the notification
     * @param title the title of the notification
     * @param report the report associated with the notification
     * @param priority the priority of the notification
     * @param notificationType the type of the notification
     * @param address the address associated with the notification
     */
    public Notification(int id, String title, Report report, Priority priority, NotificationType notificationType, Address<A, Integer> address) {
        this.id = id;
        this.title = title;
        this.report = report;
        this.priority = priority;
        this.notificationType = notificationType;
        this.address = address;
    }

    /**
     * Constructs a Notification with the specified ID and notification type.
     *
     * @param id the ID of the notification
     * @param notificationType the type of the notification
     */
    public Notification(int id, String notificationType) {
        this.id = id;
        this.title = notificationType;
        this.report = null;
        this.priority = null;
        this.notificationType = null;
        this.address = null;
    }

    /**
     * Returns the ID of the notification.
     *
     * @return the ID of the notification
     */
    public int getId() {
        return id;
    }

    /**
     * Returns the title of the notification.
     *
     * @return the title of the notification
     */
    public String getTitle() {
        return title;
    }

    /**
     * Returns the report associated with the notification.
     *
     * @return the report associated with the notification
     */
    public Report getReport() {
        return report;
    }

    /**
     * Returns the priority of the notification.
     *
     * @return the priority of the notification
     */
    public Priority getPriority() {
        return priority;
    }

    /**
     * Returns the type of the notification.
     *
     * @return the type of the notification
     */
    public NotificationType getNotificationType() {
        return notificationType;
    }

    /**
     * Returns the address associated with the notification.
     *
     * @return the address associated with the notification
     */
    public Address<A, Integer> getAddress() {
        return address;
    }

    /**
     * Returns a string representation of the notification.
     *
     * @return a string representation of the notification
     */
    @Override
    public String toString() {
        return String.format("Notification[id=%d, title='%s', report=%s, priority=%s, notificationType=%s, address=%s]",
                id, title, report, priority, notificationType, address);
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
        Notification<?> that = (Notification<?>) o;
        return id == that.id && Objects.equals(title, that.title) && Objects.equals(report, that.report) && Objects.equals(priority, that.priority) && Objects.equals(notificationType, that.notificationType) && Objects.equals(address, that.address);
    }

    /**
     * Returns a hash code value for the object.
     *
     * @return a hash code value for this object
     */
    @Override
    public int hashCode() {
        return Objects.hash(id, title, report, priority, notificationType, address);
    }
}