/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package Service;




import Data.AccountData;
import IO.FileLogger;
import Model.Account;
import Model.Transaction;
import Model.TransactionLimit;
import Model.TransactionType;
import java.util.List;

public class TransactionService {

    private TransactionLimit limit;
    private AccountData data;
    private FileLogger logger;

    public TransactionService(TransactionLimit limit, AccountData data, FileLogger logger) {
        this.limit = limit;
        this.data = data;
        this.logger = logger;
    }

    public boolean withdraw(Account acc, double amount) throws IllegalArgumentException {
        if (amount <= 0)
            throw new IllegalArgumentException("Jumlah tarik harus > 0");

        if (!limit.canWithdraw(acc, amount))
            return false;

        boolean ok = acc.withdraw(amount);

        if (ok) {
            data.saveAccount(acc);
            Transaction tx = new Transaction(TransactionType.WITHDRAW, amount, "Tarik tunai");
            data.saveTransaction(acc.getAccountNumber(), tx);
            logger.log(acc.getAccountNumber(), tx);
        }

        return ok;
    }

    public void deposit(Account acc, double amount) throws IllegalArgumentException {
        if (amount <= 0)
            throw new IllegalArgumentException("Jumlah setor harus > 0");

        acc.deposit(amount);
        data.saveAccount(acc);

        Transaction tx = new Transaction(TransactionType.DEPOSIT, amount, "Setor tunai");
        data.saveTransaction(acc.getAccountNumber(), tx);
        logger.log(acc.getAccountNumber(), tx);
    }

    public boolean transfer(Account from, String toAccNumber, double amount) throws IllegalArgumentException {
        if (amount <= 0)
            throw new IllegalArgumentException("Jumlah transfer harus > 0");

        if (!limit.canTransfer(from, amount))
            return false;

        Account to = data.findByAccountNumber(toAccNumber);
        if (to == null)
            return false;

        boolean ok = from.transferOut(amount, to);

        if (ok) {
            data.saveAccount(from);
            data.saveAccount(to);

            Transaction txOut = new Transaction(TransactionType.TRANSFER_OUT, amount, "Transfer ke " + toAccNumber);
            Transaction txIn = new Transaction(TransactionType.TRANSFER_IN, amount, "Transfer dari " + from.getAccountNumber());

            data.saveTransaction(from.getAccountNumber(), txOut);
            data.saveTransaction(to.getAccountNumber(), txIn);

            logger.log(from.getAccountNumber(), txOut);
            logger.log(to.getAccountNumber(), txIn);
        }

        return ok;
    }

    public double checkBalance(Account acc) {
        return acc.getBalance();
    }

    public List<Transaction> getTransactionHistory(Account acc) {
        return acc.getTransactions();
    }
}
