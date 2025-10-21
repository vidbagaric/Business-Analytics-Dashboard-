package org.project.entities;

import org.project.Main;
import org.project.exceptions.ChangesDeserializationException;
import org.project.exceptions.ChangesInitializationException;

import java.io.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Interface representing changes that can be serialized and deserialized.
 * Provides default methods for initializing, serializing, and deserializing changes.
 */
public interface Changes extends Serializable {

    /**
     * Initializes the changes from a file.
     * If the file is empty, it logs an info message.
     *
     * @throws ClassNotFoundException if the class of a serialized object cannot be found
     * @throws ChangesInitializationException if an error occurs during initialization
     */
    default void initialize() throws ClassNotFoundException, ChangesInitializationException {
        File file = new File("dat/changes.dat");
        if (file.length() == 0) {
            Main.getMainLogger().info("File is empty");
            return;
        }

        try (var fileInputStream = new FileInputStream(file);
             var objectInputStream = new ObjectInputStream(fileInputStream)) {

            readChangesFromFile(objectInputStream);

        } catch (IOException e) {
            String errorMessage = "Failed to initialize changes from file: " + file.getAbsolutePath();
            Main.getMainLogger().error(errorMessage, e);
            throw new ChangesInitializationException(errorMessage, e);
        }
    }

    /**
     * Reads changes from the specified ObjectInputStream and adds them to the ChangeListHolder.
     *
     * @param objectInputStream the ObjectInputStream to read changes from
     * @throws IOException if an I/O error occurs
     * @throws ClassNotFoundException if the class of a serialized object cannot be found
     */
    private void readChangesFromFile(ObjectInputStream objectInputStream) throws IOException, ClassNotFoundException {
        try {
            List<Change> changes = (ArrayList<Change>) objectInputStream.readObject();
            ChangeListHolder.getChangeList().addAll(changes);
        } catch (ClassCastException | EOFException e) {
            Main.getMainLogger().error("ClassCastException ", e);
            try (FileOutputStream fos = new FileOutputStream("dat/changes.dat")) {
                // FileOutputStream closes automatically
            } catch (IOException ioException) {
                Main.getMainLogger().error("IOException ", ioException);
            }
        }
    }

    /**
     * Serializes the changes with the specified creator, time, and change description.
     *
     * @param creator the creator of the change
     * @param time the time the change was made
     * @param change the description of the change
     */
    default void serialize(Creator creator, LocalDateTime time, String change) {
        try (var fileOutputStream = new FileOutputStream("dat/changes.dat");
             var objOutputStream = new ObjectOutputStream(fileOutputStream)) {

            ChangeListHolder.getChangeList().add(new Change(creator, change, time));
            objOutputStream.writeObject(ChangeListHolder.getChangeList());

        } catch (IOException e) {
            Main.getMainLogger().error("IOException ", e);
            e.printStackTrace();
        }
    }

    /**
     * Triggers serialization or deserialization from a thread based on the specified method.
     *
     * @param method the method to trigger ("ser" for serialization, "deser" for deserialization)
     * @param creator the creator of the change
     * @param change the description of the change
     */
    default void triggerFromThread(String method, Creator creator, String change) {
        if ("ser".equals(method)) {
            serialize(creator, LocalDateTime.now(), change);
        } else if ("deser".equals(method)) {
            try {
                deserialize();
            } catch (ChangesDeserializationException e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * Deserializes the changes from a file.
     *
     * @return the list of deserialized changes
     * @throws ChangesDeserializationException if an error occurs during deserialization
     */
    default List<Change> deserialize() throws ChangesDeserializationException {
        List<Change> changes;
        try (var fileInputStream = new FileInputStream("dat/changes.dat");
             var objectInputStream = new ObjectInputStream(fileInputStream)) {

            changes = (ArrayList<Change>) objectInputStream.readObject();

        } catch (IOException | ClassNotFoundException e) {
            String errorMessage = "Failed to deserialize changes from file: dat/changes.dat";
            Main.getMainLogger().error(errorMessage, e);
            throw new ChangesDeserializationException(errorMessage, e);
        }
        return changes;
    }
}