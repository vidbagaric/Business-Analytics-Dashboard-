package org.project.entities;

import java.util.ArrayList;
import java.util.List;

/**
 * A holder for a list of changes.
 * This class provides a static list to store changes and ensures that only one instance of the list exists.
 */
public class ChangeListHolder {
    private static final List<Change> changeList = new ArrayList<>();

    /**
     * Private constructor to prevent instantiation.
     */
    private ChangeListHolder() {
    }

    /**
     * Returns the list of changes.
     *
     * @return the list of changes
     */
    public static List<Change> getChangeList() {
        return changeList;
    }
}