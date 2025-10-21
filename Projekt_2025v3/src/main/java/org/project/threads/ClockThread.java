package org.project.threads;

import org.project.Main;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Thread responsible for updating the main stage title with the current time.
 */
public class ClockThread implements Runnable {

    /**
     * Updates the main stage title with the current time.
     */
    public void showTime(){
        Main.getMainStage().setTitle(LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")));
    }

    /**
     * Runs the clock thread, updating the time.
     */
    @Override
    public void run() {
        try{
            showTime();
        }catch (Exception e){
            Main.getMainLogger().error("Exception ",e);
            throw new RuntimeException(e);
        }
    }
}
