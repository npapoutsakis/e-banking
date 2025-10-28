package ebanking.model.dao;

import ebanking.model.transactions.Transaction;
import java.util.List;

// transactions.csv
public class TransactionDAO implements DAO<Transaction> {

    public TransactionDAO() {}

    @Override
    public boolean insert(Transaction object) {
        return false;
    }

    @Override
    public boolean delete(Transaction object) {
        return false;
    }

    @Override
    public Transaction findById(String id) {
        return null;
    }

    @Override
    public List<Transaction> getEntities() {
        return List.of();
    }
}
