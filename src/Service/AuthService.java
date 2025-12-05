/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package Service;

import Data.AccountData;
import Model.Account;

public class AuthService {
    private final AccountData repo;

    public AuthService(AccountData repo) {
        this.repo = repo;
    }

    public Account login(String accountNumber, String pin) {
        Account acc = repo.findByAccountNumber(accountNumber);
        if (acc != null && acc.verifyPin(pin)) {
            return acc;
        }
        return null;
    }
}