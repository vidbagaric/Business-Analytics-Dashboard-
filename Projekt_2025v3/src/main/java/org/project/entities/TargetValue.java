package org.project.entities;

/**
 * Represents a target value.
 * This class is a record that implements the Target interface.
 *
 * @param value the value of the target
 */
public record TargetValue(Double value) implements Target {

    /**
     * Returns the value of the target.
     *
     * @return the value of the target
     */
    @Override
    public double getValue() {
        return value;
    }

    /**
     * Returns a string representation of the target value.
     *
     * @return a string representation of the target value
     */
    @Override
    public String toString() {
        return String.valueOf(value);
    }
}