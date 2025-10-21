package org.project.entities;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Represents a type of notification with a name.
 */
public class NotificationType {
    private static final Map<String, NotificationType> NOTIFICATION_TYPES;

    static {
        Map<String, NotificationType> notificationTypes = new HashMap<>();
        notificationTypes.put("ERROR", new NotificationType("ERROR"));
        notificationTypes.put("WARNING", new NotificationType("WARNING"));
        notificationTypes.put("INFO", new NotificationType("INFO"));
        NOTIFICATION_TYPES = Collections.unmodifiableMap(notificationTypes);
    }

    private String name;

    /**
     * Constructs a NotificationType with the specified name.
     *
     * @param name the name of the notification type
     */
    public NotificationType(String name) {
        this.name = name;
    }

    /**
     * Returns the name of the notification type.
     *
     * @return the name of the notification type
     */
    public String getName() {
        return name;
    }

    /**
     * Returns an unmodifiable map of all notification types.
     *
     * @return an unmodifiable map of all notification types
     */
    public static Map<String, NotificationType> getNotificationTypes() {
        return NOTIFICATION_TYPES;
    }

    /**
     * Returns an observable list of all notification types.
     *
     * @return an observable list of all notification types
     */
    public static ObservableList<NotificationType> getNotificationTypeNames() {
        return FXCollections.observableArrayList(NOTIFICATION_TYPES.values());
    }

    /**
     * Checks if the specified notification type is valid.
     *
     * @param notificationType the notification type to check
     * @return true if the notification type is valid, false otherwise
     */
    public static boolean isValidNotificationType(String notificationType) {
        return NOTIFICATION_TYPES.containsKey(notificationType);
    }

    /**
     * Returns the hash code value of the specified notification type.
     *
     * @param notificationType the notification type
     * @return the hash code value of the notification type
     */
    public static Integer getNotificationTypeValue(String notificationType) {
        return NOTIFICATION_TYPES.get(notificationType).hashCode();
    }

    /**
     * Returns the NotificationType corresponding to the specified name.
     *
     * @param name the name of the notification type
     * @return the NotificationType corresponding to the specified name
     * @throws IllegalArgumentException if the notification type is invalid
     */
    public static NotificationType fromString(String name) {
        NotificationType type = NOTIFICATION_TYPES.get(name.toUpperCase());
        if (type == null) {
            throw new IllegalArgumentException("Invalid notification type: " + name);
        }
        return type;
    }

    /**
     * Returns a string representation of the notification type.
     *
     * @return a string representation of the notification type
     */
    @Override
    public String toString() {
        return name;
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
        NotificationType that = (NotificationType) o;
        return Objects.equals(name, that.name);
    }

    /**
     * Returns a hash code value for the object.
     *
     * @return a hash code value for this object
     */
    @Override
    public int hashCode() {
        return Objects.hash(name);
    }
}