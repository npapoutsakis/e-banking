package ebanking.model.dao;

import ebanking.model.accounts.Account;

import java.util.List;
// accounts.csv
public class AccountDAO implements DAO<Account> {

    public  AccountDAO() {}

    @Override
    public boolean insert(Account object) {
        return false;
    }

    @Override
    public boolean delete(Account object) {
        return false;
    }

    @Override
    public Account findById(String id) {
        return null;
    }

    @Override
    public List<Account> getEntities() {
        return List.of();
    }
}
