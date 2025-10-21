package org.project.threads;

import org.project.controllers.ChangesShowController;
import org.project.entities.Changes;

/**
 * Thread responsible for deserializing changes and updating the changes show controller.
 */
public class DeserializeThread implements Runnable {

    private Changes changes;

    private Object lock = new Object();
    private ChangesShowController changesShowController;

    /**
     * Constructs a new DeserializeThread.
     *
     * @param changes the changes entity to be deserialized
     * @param lock the lock object for synchronization
     * @param changesShowController the controller to be updated after deserialization
     */
    public DeserializeThread(Changes changes, Object lock, ChangesShowController changesShowController) {
        this.changes = changes;
        this.lock = lock;
        this.changesShowController = changesShowController;
    }

    /**
     * Runs the deserialization process, updating the changes show controller at regular intervals.
     */
    @Override
    public void run() {
        boolean run = true;
        while (run){
            synchronized (lock) {
                try {
                    Thread.sleep(1000);

                    changes.triggerFromThread("deser",null,"");
                    changesShowController.triggerFromThread();
                } catch (InterruptedException e) {
                    run = false;
                    e.printStackTrace();
                    Thread.currentThread().interrupt();
                }
            }
        }
    }
}