/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package IO;

import Model.Transaction;

import java.io.IOException;
import java.nio.file.*;
import java.time.format.DateTimeFormatter;

public class FileLogger {
    private Path logFile;

    public FileLogger(String path) {
        this.logFile = Paths.get(path);
        try {
            if (!Files.exists(logFile.getParent())) {
                Files.createDirectories(logFile.getParent());
            }
            if (!Files.exists(logFile)) {
                Files.createFile(logFile);
            }
        } catch (IOException e) {
            System.err.println("Gagal inisialisasi log file: " + e.getMessage());
        }
    }

    public synchronized void log(String accountNumber, Transaction tx) {
        String entry = String.format("[%s] %s - %s - %.0f - %s%n",
                tx.getDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")),
                accountNumber,
                tx.getType().name(),
                tx.getAmount(),
                tx.getNote()
        );
        try {
            Files.write(logFile, entry.getBytes(), StandardOpenOption.APPEND);
        } catch (IOException e) {
            System.err.println("Gagal menulis log: " + e.getMessage());
        }
    }

    public Path getLogFile() { return logFile; }
}

