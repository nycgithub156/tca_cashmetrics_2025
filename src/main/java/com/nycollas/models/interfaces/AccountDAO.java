package com.nycollas.models.interfaces;

import java.util.List;

import com.nycollas.models.Account;

public interface AccountDAO {
    void createAccount(Account account);
    Account findDefaultAccountByUser(int userId);
    Account findAccountById(int accountId);
    List<Account> findAccountsByUser(int userId);
    void softDeleteAccount(int accountId, int userId);
}
