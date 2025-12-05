/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package Model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Account {
    private String accountNumber;
    private String pin;
    private double balance;

    // daily tracking for varian C
    private double dailyWithdraw;
    private double dailyTransfer;
    private LocalDate lastResetDate;

    // local cache of transactions (in-memory). DB-backed app will also persist to DB.
    private List<Transaction> transactions = new ArrayList<>();

    public Account(String accountNumber, String pin, double balance) {
        this.accountNumber = accountNumber;
        this.pin = pin;
        this.balance = balance;
        this.lastResetDate = LocalDate.now();
        this.dailyWithdraw = 0;
        this.dailyTransfer = 0;
        this.lastResetDate = LocalDate.now();
    }

    public String getAccountNumber() { return accountNumber; }
    public String getPin() { return pin; } // use cautiously
    public double getBalance() { return balance; }

    public double getDailyWithdraw() { return dailyWithdraw; }
    public double getDailyTransfer() { return dailyTransfer; }
    public LocalDate getLastResetDate() { return lastResetDate; }

    public List<Transaction> getTransactions() { return transactions; }

    public boolean verifyPin(String inputPin) {
        return this.pin != null && this.pin.equals(inputPin);
    }

    public void resetDailyLimitIfNewDay() {
        LocalDate today = LocalDate.now();
        if (!lastResetDate.isEqual(today)) {
            dailyWithdraw = 0;
            dailyTransfer = 0;
            lastResetDate = today;
        }
    }

    public boolean withdraw(double amount) {
        resetDailyLimitIfNewDay();
        if (amount <= 0) return false;
        if (balance >= amount) {
            balance -= amount;
            dailyWithdraw += amount;
            Transaction t = new Transaction(TransactionType.WITHDRAW, amount, "Tarik tunai");
            addTransaction(t);
            return true;
        }
        return false;
    }

    public void deposit(double amount) {
        if (amount <= 0) return;
        balance += amount;
        Transaction t = new Transaction(TransactionType.DEPOSIT, amount, "Setor tunai");
        addTransaction(t);
    }

    public boolean transferOut(double amount, Account toAccount) {
        resetDailyLimitIfNewDay();
        if (amount <= 0) return false;
        if (balance >= amount) {
            balance -= amount;
            dailyTransfer += amount;
            this.addTransaction(new Transaction(TransactionType.TRANSFER_OUT, amount, "Transfer ke " + toAccount.getAccountNumber()));
            toAccount.addTransaction(new Transaction(TransactionType.TRANSFER_IN, amount, "Transfer dari " + this.accountNumber));
            toAccount.balance += amount;
            return true;
        }
        return false;
    }

    public void addTransaction(Transaction t) {
        transactions.add(t);
    }

    // used by DB load/save
    public void setDailyWithdraw(double v) { this.dailyWithdraw = v; }
    public void setDailyTransfer(double v) { this.dailyTransfer = v; }
    public void setLastResetDate(LocalDate d) { this.lastResetDate = d; }
    public void setBalance(double b) { this.balance = b; }

    // toString for debug
    @Override
    public String toString() {
        return String.format("Account[%s] Balance=%.0f", accountNumber, balance);
    }
}
