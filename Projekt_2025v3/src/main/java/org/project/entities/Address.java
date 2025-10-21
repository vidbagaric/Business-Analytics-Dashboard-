package org.project.entities;

import java.util.Objects;

/**
 * Represents an address with a street name and street number.
 *
 * @param <S> the type of the street name
 * @param <N> the type of the street number
 */
public class Address<S, N> {
    private final S streetName;
    private final N streetNumber;

    /**
     * Constructs an Address with the specified street name and street number.
     *
     * @param streetName the name of the street
     * @param streetNumber the number of the street
     */
    public Address(S streetName, N streetNumber) {
        this.streetName = streetName;
        this.streetNumber = streetNumber;
    }

    /**
     * Constructs an Address from a single string.
     * The string should contain the street name and street number separated by a space.
     *
     * @param add the address string
     */
    public Address(String add) {
        String[] split = add.split(" ");
        this.streetName = (S) split[0];
        this.streetNumber = (N) (Number) Integer.parseInt(split[1]);
    }

    /**
     * Returns the street name.
     *
     * @return the street name
     */
    public S getStreetName() {
        return streetName;
    }

    /**
     * Returns the street number.
     *
     * @return the street number
     */
    public N getStreetNumber() {
        return streetNumber;
    }

    /**
     * Returns the address.
     *
     * @return the address
     */
    public Address<S, N> getAddress() {
        return this;
    }

    /**
     * Returns a string representation of the address.
     *
     * @return a string representation of the address
     */
    @Override
    public String toString() {
        return streetName + " " + streetNumber;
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
        Address<?, ?> address = (Address<?, ?>) o;
        return Objects.equals(streetName, address.streetName) && Objects.equals(streetNumber, address.streetNumber);
    }

    /**
     * Returns a hash code value for the object.
     *
     * @return a hash code value for this object
     */
    @Override
    public int hashCode() {
        return Objects.hash(streetName, streetNumber);
    }
}