package org.project.entities;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Represents a Key Performance Indicator (KPI) with a description, target value, current value, and category.
 */
public class KPI extends KPI_Info {
    private final String description;
    private final TargetValue targetValue;
    private double currentValue;
    private final Category category;

    private KPI(Builder builder) {
        super(builder.id, builder.name, builder.creationDate);
        this.description = builder.description;
        this.targetValue = builder.targetValue;
        this.currentValue = builder.currentValue;
        this.category = builder.category;
    }

    /**
     * Returns the description of the KPI.
     *
     * @return the description of the KPI
     */
    public String getDescription() {
        return description;
    }

    /**
     * Returns the target value of the KPI.
     *
     * @return the target value of the KPI
     */
    public TargetValue getTargetValue() {
        return targetValue;
    }

    /**
     * Returns the current value of the KPI.
     *
     * @return the current value of the KPI
     */
    public double getCurrentValue() {
        return currentValue;
    }

    /**
     * Returns the category of the KPI.
     *
     * @return the category of the KPI
     */
    public Category getCategory() {
        return category;
    }

    /**
     * Calculates the achievement percentage of the KPI.
     *
     * @return the achievement percentage of the KPI
     */
    public double calculateAchievementPercentage() {
        return (currentValue / (targetValue != null ? targetValue.getValue() : 1)) * 100;
    }

    /**
     * Builder class for constructing KPI instances.
     */
    public static class Builder {
        private int id;
        private String name;
        private LocalDate creationDate;
        private String description;
        private TargetValue targetValue;
        private double currentValue;
        private Category category;

        /**
         * Sets the ID of the KPI.
         *
         * @param id the ID of the KPI
         * @return the Builder instance
         */
        public Builder setId(int id) {
            this.id = id;
            return this;
        }

        /**
         * Sets the name of the KPI.
         *
         * @param name the name of the KPI
         * @return the Builder instance
         */
        public Builder setName(String name) {
            this.name = name;
            return this;
        }

        /**
         * Sets the creation date of the KPI.
         *
         * @param creationDate the creation date of the KPI
         * @return the Builder instance
         */
        public Builder setCreationDate(LocalDate creationDate) {
            this.creationDate = creationDate;
            return this;
        }

        /**
         * Sets the description of the KPI.
         *
         * @param description the description of the KPI
         * @return the Builder instance
         */
        public Builder setDescription(String description) {
            this.description = description;
            return this;
        }

        /**
         * Sets the target value of the KPI.
         *
         * @param targetValue the target value of the KPI
         * @return the Builder instance
         */
        public Builder setTargetValue(TargetValue targetValue) {
            this.targetValue = targetValue;
            return this;
        }

        /**
         * Sets the current value of the KPI.
         *
         * @param currentValue the current value of the KPI
         * @return the Builder instance
         */
        public Builder setCurrentValue(double currentValue) {
            this.currentValue = currentValue;
            return this;
        }

        /**
         * Sets the category of the KPI.
         *
         * @param category the category of the KPI
         * @return the Builder instance
         */
        public Builder setCategory(Category category) {
            this.category = category;
            return this;
        }

        /**
         * Builds and returns a KPI instance.
         *
         * @return a new KPI instance
         */
        public KPI build() {
            return new KPI(this);
        }
    }

    /**
     * Returns a string representation of the KPI.
     *
     * @return a string representation of the KPI
     */
    @Override
    public String toString() {
        return String.format("KPI[id=%d, name='%s', currentValue=%.2f, targetValue=%.2f, achievement=%.2f%%]",
                getId(), getName(), currentValue, targetValue != null ? targetValue.getValue() : 0, calculateAchievementPercentage());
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
        KPI kpi = (KPI) o;
        return Double.compare(currentValue, kpi.currentValue) == 0 && Objects.equals(description, kpi.description) && Objects.equals(targetValue, kpi.targetValue) && category == kpi.category;
    }

    /**
     * Returns a hash code value for the object.
     *
     * @return a hash code value for this object
     */
    @Override
    public int hashCode() {
        return Objects.hash(description, targetValue, currentValue, category);
    }
}