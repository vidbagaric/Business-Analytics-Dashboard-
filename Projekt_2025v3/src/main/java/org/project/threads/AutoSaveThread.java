package org.project.threads;

import org.project.Main;
import org.project.database.Database;
import org.project.database.KPIsDatabase;
import org.project.database.NotificationDatabase;
import org.project.database.ReportDatabase;
import org.project.entities.KPI;
import org.project.entities.Notification;
import org.project.entities.Report;

import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * Thread responsible for automatically saving data at regular intervals.
 */
public class AutoSaveThread implements Runnable {

    private volatile boolean running = true;
    private final Database database;
    private boolean start;

    /**
     * Constructs a new AutoSaveThread.
     *
     * @param database the database instance to use for saving data
     * @param start whether to start the auto-save process immediately
     */
    public AutoSaveThread(Database database,boolean start) {
        this.database = database;
        this.start = start;
    }

    /**
     * Runs the auto-save process, saving data at regular intervals.
     */
    @Override
    public void run() {
        while (running) {
            try {
                if(!start){
                    saveAllData();
                    start = false;
                }
                TimeUnit.MINUTES.sleep(5);
            } catch (InterruptedException e) {
                Main.getMainLogger().error("InterruptedException ", e);
                Thread.currentThread().interrupt();
            } catch (Exception e) {
                Main.getMainLogger().error("Exception ", e);
                e.printStackTrace();
            }
        }
    }

    /**
     * Stops the auto-save process.
     */
    public void stop() {
        running = false;
    }

    /**
     * Saves all data to the database.
     */
    private void saveAllData() {
        try {
            List<KPI> kpis = KPIsDatabase.getAllKPIs();
            for (KPI kpi : kpis) {
                KPIsDatabase.updateKPIDatabase(kpi);
            }

            List<Report> reports = ReportDatabase.getAllReports();
            for (Report report : reports) {
                ReportDatabase.updateReport(report);
            }

            List<Notification<String>> notifications = NotificationDatabase.getAllNotifications();
            for (Notification notification : notifications) {
                NotificationDatabase.updateNotification(notification);
            }

            Main.getMainLogger().info("All data saved successfully.");
        } catch (Exception e) {
            Main.getMainLogger().error("Exception ", e);
            Main.getMainLogger().error("Error while saving data: {}", e.getMessage());
        }
    }
}