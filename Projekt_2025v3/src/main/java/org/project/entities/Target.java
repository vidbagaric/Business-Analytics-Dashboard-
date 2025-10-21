package org.project.entities;

/**
 * Represents a target with a value.
 */
public sealed interface Target permits TargetValue {
    /**
     * Returns the value of the target.
     *
     * @return the value of the target
     */
    double getValue();
}