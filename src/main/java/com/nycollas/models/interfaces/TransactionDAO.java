package com.nycollas.models.interfaces;

import java.util.List;
import java.util.Map;

import com.nycollas.models.Transaction;

public interface TransactionDAO {
    float sumByType(int userId, int accountId, String type);
    List<Transaction> findLastTransactionsByUserAndAccount(int userId, int accountId, int limit); 
    void registerTransaction(Transaction transaction);
    List<Transaction> findTransactionsFromTheLastNMonths(int userId, int accountId, int N);
    List<Map<String, Object>> getDistribution(int userId, int accountId, int months);
}
