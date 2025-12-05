/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package Model;

public class TransactionLimit {
    private double maxWithdrawDaily;
    private double maxTransferDaily;

    public TransactionLimit(double maxWithdrawDaily, double maxTransferDaily) {
        this.maxWithdrawDaily = maxWithdrawDaily;
        this.maxTransferDaily = maxTransferDaily;
    }

    public boolean canWithdraw(Account acc, double amount) {
        acc.resetDailyLimitIfNewDay();
        return (acc.getDailyWithdraw() + amount) <= maxWithdrawDaily;
    }

    public boolean canTransfer(Account acc, double amount) {
        acc.resetDailyLimitIfNewDay();
        return (acc.getDailyTransfer() + amount) <= maxTransferDaily;
    }

    public double getMaxWithdrawDaily() { return maxWithdrawDaily; }
    public double getMaxTransferDaily() { return maxTransferDaily; }
}
