package org.project.entities;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.util.Collections;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * Represents a priority level with a name.
 */
public class Priority {
    private static final Set<Priority> PRIORITIES;

    static {
        Set<Priority> priorities = new HashSet<>();
        priorities.add(new Priority("LOW"));
        priorities.add(new Priority("MEDIUM"));
        priorities.add(new Priority("HIGH"));
        PRIORITIES = Collections.unmodifiableSet(priorities);
    }

    private String name;

    /**
     * Constructs a Priority with the specified name.
     *
     * @param name the name of the priority
     */
    public Priority(String name) {
        this.name = name;
    }

    /**
     * Returns the name of the priority.
     *
     * @return the name of the priority
     */
    public String getName() {
        return name;
    }

    /**
     * Returns an unmodifiable set of all priorities.
     *
     * @return an unmodifiable set of all priorities
     */
    public static Set<Priority> getPriorities() {
        return PRIORITIES;
    }

    /**
     * Returns an observable list of all priority names.
     *
     * @return an observable list of all priority names
     */
    public static ObservableList<Priority> getPriorityNames() {
        return FXCollections.observableArrayList(PRIORITIES);
    }

    /**
     * Checks if the specified priority is valid.
     *
     * @param priority the priority to check
     * @return true if the priority is valid, false otherwise
     */
    public static boolean isValidPriority(String priority) {
        return PRIORITIES.stream().anyMatch(p -> p.getName().equals(priority));
    }

    /**
     * Returns the Priority corresponding to the specified name.
     *
     * @param name the name of the priority
     * @return the Priority corresponding to the specified name
     * @throws IllegalArgumentException if the priority is invalid
     */
    public static Priority fromString(String name) {
        return PRIORITIES.stream()
                .filter(p -> p.getName().equalsIgnoreCase(name))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Invalid priority: " + name));
    }

    /**
     * Returns a string representation of the priority.
     *
     * @return a string representation of the priority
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
        Priority priority = (Priority) o;
        return Objects.equals(name, priority.name);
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