/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package Model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Transaction {
    private int id; // optional for DB
    private LocalDateTime date;
    private TransactionType type;
    private double amount;
    private String note;

    public Transaction(TransactionType type, double amount, String note) {
        this.date = LocalDateTime.now();
        this.type = type;
        this.amount = amount;
        this.note = note;
    }

    // Constructor with date (for DB read)
    public Transaction(int id, LocalDateTime date, TransactionType type, double amount, String note) {
        this.id = id;
        this.date = date;
        this.type = type;
        this.amount = amount;
        this.note = note;
    }

    public LocalDateTime getDate() { return date; }
    public TransactionType getType() { return type; }
    public double getAmount() { return amount; }
    public String getNote() { return note; }
    public int getId() { return id; }

    @Override
    public String toString() {
        DateTimeFormatter f = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return String.format("[%s] %s : %.0f - %s", date.format(f), type.name(), amount, note);
    }
}
