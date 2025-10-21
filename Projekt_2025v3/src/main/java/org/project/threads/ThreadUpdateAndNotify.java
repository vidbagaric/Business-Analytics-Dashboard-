package org.project.threads;

import org.project.controllers.ViewDashboardController;

/**
 * Thread responsible for updating the view dashboard controller at regular intervals.
 */
public class ThreadUpdateAndNotify implements Runnable {
    private ViewDashboardController viewDashboardController;

    /**
     * Constructs a new ThreadUpdateAndNotify.
     *
     * @param viewDashboardController the controller to be updated
     */
    public ThreadUpdateAndNotify(ViewDashboardController viewDashboardController) {
        this.viewDashboardController = viewDashboardController;
    }

    /**
     * Runs the update and notify process, updating the view dashboard controller at regular intervals.
     */
    @Override
    public void run() {
        boolean run = true;
        while (run){
            try {
                Thread.sleep(1000);

                viewDashboardController.triggerFromThread();
            } catch (InterruptedException e) {
                run = false;
                e.printStackTrace();
                Thread.currentThread().interrupt();
            }
        }
    }
}