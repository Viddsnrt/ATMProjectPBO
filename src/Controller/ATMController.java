/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package Controller;

import Data.AccountData;
import IO.FileLogger;
import Model.Account;
import Model.Transaction;
import Service.AuthService;
import Service.TransactionService;
import java.util.List;


public class ATMController {
    private AuthService authService;
    private TransactionService txService;
    private FileLogger logger;
    private Account currentUser;
    private AccountData repo;


    public ATMController(AuthService authService, TransactionService txService, AccountData repo, FileLogger logger) {
        this.authService = authService;
        this.txService = txService;
        this.repo = repo;
        this.logger = logger;
    }

    public boolean login(String accNumber, String pin) {
        Account acc = authService.login(accNumber, pin);
        if (acc != null) {
            this.currentUser = acc;
            return true;
        }
        return false;
    }

    public void logout() {
        this.currentUser = null;
    }

    public Account getCurrentUser() { return currentUser; }

    public double checkBalance() {
        if (currentUser == null) throw new IllegalStateException("User belum login");
        return txService.checkBalance(currentUser);
    }

    public boolean withdraw(double amount) {
        if (currentUser == null) throw new IllegalStateException("User belum login");
        try {
            return txService.withdraw(currentUser, amount);
        } catch (IllegalArgumentException ex) {
            System.err.println("Input error: " + ex.getMessage());
            return false;
        }
    }

    public void deposit(double amount) {
        if (currentUser == null) throw new IllegalStateException("User belum login");
        try {
            txService.deposit(currentUser, amount);
        } catch (IllegalArgumentException ex) {
            System.err.println("Input error: " + ex.getMessage());
        }
    }

    public boolean transfer(String toAcc, double amount) {
        if (currentUser == null) throw new IllegalStateException("User belum login");
        try {
            return txService.transfer(currentUser, toAcc, amount);
        } catch (IllegalArgumentException ex) {
            System.err.println("Input error: " + ex.getMessage());
            return false;
        }
    }

    public List<Transaction> getHistory() {
        if (currentUser == null) throw new IllegalStateException("User belum login");
        return txService.getTransactionHistory(currentUser);
    }
}

