/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package Main;

import Controller.ATMController;
import Data.AccountData;
import IO.FileLogger;
import Model.TransactionLimit;
import Service.AuthService;
import Service.TransactionService;

import java.nio.file.Paths;
import java.util.List;
import java.util.Scanner;

public class ATMApp {

    public static void main(String[] args) {

        // batas transaksi harian (Varian C)
        TransactionLimit limit = new TransactionLimit(1_000_000, 5_000_000);

        // logger untuk menyimpan transaksi ke file
        FileLogger logger = new FileLogger(Paths.get("logs", "transaction_log.txt").toString());

        // data repository (MySQL)
        AccountData data = new AccountData();

        // services
        AuthService authService = new AuthService(data);
        TransactionService txService = new TransactionService(limit, data, logger);

        // controller
        ATMController atm = new ATMController(authService, txService, data, logger);

        Scanner sc = new Scanner(System.in);
        System.out.println("=== Welcome to ATM Simulation (Varian C: batas transaksi) ===");

        while (true) {
            if (atm.getCurrentUser() == null) {
                System.out.println("\n1) Login\n0) Exit\nChoose: ");
                String choice = sc.nextLine().trim();

                if (choice.equals("1")) {
                    System.out.print("Account number: ");
                    String acc = sc.nextLine().trim();
                    System.out.print("PIN: ");
                    String pin = sc.nextLine().trim();

                    boolean ok = atm.login(acc, pin);
                    if (ok) {
                        System.out.println("Login sukses. Selamat datang " + acc);
                    } else {
                        System.out.println("Login gagal. Periksa nomor akun / PIN.");
                    }

                } else if (choice.equals("0")) {
                    System.out.println("Terima kasih, keluar.");
                    break;
                } else {
                    System.out.println("Pilihan tidak valid.");
                }

            } else {  // sudah login

                System.out.println("\nMenu:");
                System.out.println("1) Cek Saldo");
                System.out.println("2) Tarik Tunai");
                System.out.println("3) Setor Tunai");
                System.out.println("4) Transfer");
                System.out.println("5) Riwayat Transaksi");
                System.out.println("6) Logout");
                System.out.print("Pilih: ");
                String c = sc.nextLine().trim();

                try {
                    switch (c) {
                        case "1":
                            double bal = atm.checkBalance();
                            System.out.printf("Saldo: %.0f%n", bal);
                            break;

                        case "2":
                            System.out.print("Jumlah tarik: ");
                            double amtW = Double.parseDouble(sc.nextLine().trim());
                            boolean okW = atm.withdraw(amtW);
                            if (okW) System.out.println("Tarik berhasil.");
                            else System.out.println("Tarik gagal: saldo/limit tidak mencukupi.");
                            break;

                        case "3":
                            System.out.print("Jumlah setor: ");
                            double amtD = Double.parseDouble(sc.nextLine().trim());
                            atm.deposit(amtD);
                            System.out.println("Setor berhasil.");
                            break;

                        case "4":
                            System.out.print("Nomor tujuan: ");
                            String toAcc = sc.nextLine().trim();
                            System.out.print("Jumlah transfer: ");
                            double amtT = Double.parseDouble(sc.nextLine().trim());
                            boolean okT = atm.transfer(toAcc, amtT);
                            if (okT) System.out.println("Transfer berhasil.");
                            else System.out.println("Transfer gagal: rekening tujuan tidak ditemukan/saldo/limit tidak mencukupi.");
                            break;

                        case "5":
                            List history = atm.getHistory();
                            if (history.isEmpty()) System.out.println("Belum ada transaksi.");
                            else history.forEach(System.out::println);
                            break;

                        case "6":
                            atm.logout();
                            System.out.println("Logout sukses.");
                            break;

                        default:
                            System.out.println("Pilihan tidak valid.");
                    }

                } catch (NumberFormatException nfe) {
                    System.out.println("Input jumlah tidak valid.");

                } catch (Exception ex) {
                    System.out.println("Terjadi error: " + ex.getMessage());
                    ex.printStackTrace();
                }
            }
        }

        sc.close();
    }
}

