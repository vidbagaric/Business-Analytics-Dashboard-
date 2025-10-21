package org.project.threads;

import org.project.entities.Changes;
import org.project.entities.Creator;
import org.project.Main;

/**
 * Thread responsible for serializing changes and updating the creator.
 */
public class SerializeThread implements Runnable {
    private Changes changes;
    private Creator creator;
    private String lastChange = "No changes recorded.";

    private Object lock = new Object();

    /**
     * Constructs a new SerializeThread.
     *
     * @param changes the changes entity to be serialized
     * @param lock the lock object for synchronization
     * @param creator the creator entity to be updated after serialization
     */
    public SerializeThread(Changes changes, Object lock, Creator creator) {
        this.changes = changes;
        this.lock = lock;
        this.creator = creator;
    }

    /**
     * Runs the serialization process, updating the creator at regular intervals.
     */
    @Override
    public void run() {
        boolean run = true;
        while (run){
            synchronized (lock) {
                try {
                    Thread.sleep(1000);

                    if(!Main.getLastChange().equals(lastChange)){
                        changes.triggerFromThread("ser",creator,Main.getLastChange());
                        lastChange = Main.getLastChange();
                    }
                } catch (InterruptedException e) {
                    run = false;
                    e.printStackTrace();
                    Thread.currentThread().interrupt();
                }
            }
        }
    }
}