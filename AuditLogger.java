package com.example.pos;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class AuditLogger {

    private static final String LOG_FILE = System.getProperty("user.home") + "/coffee_pos_audit.log";
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static void log(int userId, String action, String message) {
        String line = String.format("%s | userId=%d | action=%s | %s",
                LocalDateTime.now().format(FMT), userId, action, message);
        try (PrintWriter out = new PrintWriter(new FileWriter(LOG_FILE, true))) {
            out.println(line);
        } catch (IOException e) {
            System.err.println("Cannot write audit log: " + e.getMessage());
        }
    }
}
