/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package Data;

import Model.Account;
import Model.Transaction;
import Model.TransactionType;


import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

public class AccountData {

    public AccountData() {
        try (Connection conn = DBConnection.getConnection()) {
            initTables(conn);
            seedAccountsIfEmpty(conn);
        } catch (SQLException e) {
            System.err.println("Gagal melakukan inisialisasi DB MySQL: " + e.getMessage());
        }
    }

    // ======================
    //  TABLE INITIALIZATION
    // ======================
    private void initTables(Connection conn) throws SQLException {
        String sqlAccounts = """
            CREATE TABLE IF NOT EXISTS accounts (
                account_number VARCHAR(20) PRIMARY KEY,
                pin VARCHAR(10) NOT NULL,
                balance DOUBLE,
                daily_withdraw DOUBLE,
                daily_transfer DOUBLE,
                last_reset_date DATE
            )
        """;

        String sqlTransactions = """
            CREATE TABLE IF NOT EXISTS transactions (
                id INT AUTO_INCREMENT PRIMARY KEY,
                account_number VARCHAR(20),
                type VARCHAR(20),
                amount DOUBLE,
                note VARCHAR(255),
                created_at DATETIME,
                FOREIGN KEY (account_number) REFERENCES accounts(account_number)
            )
        """;

        try (Statement st = conn.createStatement()) {
            st.execute(sqlAccounts);
            st.execute(sqlTransactions);
        }
    }

    // ==========================
    //   SEED 2 DEFAULT ACCOUNTS
    // ==========================
    private void seedAccountsIfEmpty(Connection conn) throws SQLException {
        String sql = "SELECT COUNT(*) FROM accounts";
        int count = 0;

        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) count = rs.getInt(1);
        }

        if (count == 0) {
            System.out.println("Seeding default accounts...");
            saveAccount(new Account("123456", "1111", 2000000));
            saveAccount(new Account("654321", "2222", 1500000));
        }
    }

    // =====================
    //  FIND ACCOUNT BY ID
    // =====================
    public Account findByAccountNumber(String accNumber) {
        String sql = "SELECT * FROM accounts WHERE account_number = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, accNumber);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                Account acc = mapToAccount(rs);
                loadTransactions(acc, conn);
                return acc;
            }

        } catch (SQLException e) {
            System.err.println("DB Error (findByAccountNumber): " + e.getMessage());
        }

        return null;
    }

    private Account mapToAccount(ResultSet rs) throws SQLException {
        String number = rs.getString("account_number");
        String pin = rs.getString("pin");
        double balance = rs.getDouble("balance");

        Account acc = new Account(number, pin, balance);

        acc.setDailyWithdraw(rs.getDouble("daily_withdraw"));
        acc.setDailyTransfer(rs.getDouble("daily_transfer"));

        java.sql.Date lastReset = rs.getDate("last_reset_date");
        if (lastReset != null) {
            acc.setLastResetDate(lastReset.toLocalDate());
        }

        return acc;
    }

    // ======================
    //  SAVE / UPDATE ACCOUNT
    // ======================
    public void saveAccount(Account acc) {
        String sql = """    
            INSERT INTO accounts (account_number, pin, balance, daily_withdraw, daily_transfer, last_reset_date)
            VALUES (?, ?, ?, ?, ?, ?)
            ON DUPLICATE KEY UPDATE
                pin=VALUES(pin),
                balance=VALUES(balance),
                daily_withdraw=VALUES(daily_withdraw),
                daily_transfer=VALUES(daily_transfer),
                last_reset_date=VALUES(last_reset_date)
        """;

        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, acc.getAccountNumber());
            ps.setString(2, acc.getPin());
            ps.setDouble(3, acc.getBalance());
            ps.setDouble(4, acc.getDailyWithdraw());
            ps.setDouble(5, acc.getDailyTransfer());
//            ps.setDate(6, Date.valueOf(acc.getLastResetDate()));

            ps.executeUpdate();

        } catch (SQLException e) {
            System.err.println("Error saveAccount: " + e.getMessage());
        }
    }

    // ======================
    //  SAVE TRANSACTION
    // ======================
    public void saveTransaction(String accNumber, Transaction tx) {
        String sql = """
            INSERT INTO transactions (account_number, type, amount, note, created_at)
            VALUES (?, ?, ?, ?, ?)
        """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, accNumber);
            ps.setString(2, tx.getType().name());
            ps.setDouble(3, tx.getAmount());
            ps.setString(4, tx.getNote());
            ps.setTimestamp(5, Timestamp.valueOf(tx.getDate()));

            ps.executeUpdate();

        } catch (SQLException e) {
            System.err.println("Error saveTransaction: " + e.getMessage());
        }
    }

    // ======================
    //  LOAD TRANSACTION HISTORY
    // ======================
    private void loadTransactions(Account acc, Connection conn) {
        String sql = """
            SELECT id, type, amount, note, created_at
            FROM transactions
            WHERE account_number = ?
            ORDER BY created_at DESC
        """;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, acc.getAccountNumber());

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                int id = rs.getInt("id");
                String type = rs.getString("type");
                double amount = rs.getDouble("amount");
                String note = rs.getString("note");
                LocalDateTime createdAt = rs.getTimestamp("created_at").toLocalDateTime();

                Transaction tx = new Transaction(id, createdAt,
                        TransactionType.valueOf(type), amount, note);

                acc.addTransaction(tx);
            }

        } catch (SQLException e) {
            System.err.println("Error loadTransactions: " + e.getMessage());
        }
    }
}

