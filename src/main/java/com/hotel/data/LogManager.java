package com.hotel.data;

import java.io.IOException;
import java.io.RandomAccessFile;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class LogManager {
    private static final String LOG_FILE = "hotel_transactions.log";
    private static final DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss");

    public static synchronized void logTransaction(String message) {
        try (RandomAccessFile raf = new RandomAccessFile(LOG_FILE, "rw")) {
            raf.seek(raf.length()); // Move to end of file
            String timestamp = dtf.format(LocalDateTime.now());
            raf.writeBytes("[" + timestamp + "] " + message + "\n");
        } catch (IOException e) {
            System.err.println("Error writing to log: " + e.getMessage());
        }
    }
}
