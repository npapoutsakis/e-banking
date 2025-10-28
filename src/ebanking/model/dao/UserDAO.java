package ebanking.model.dao;

import ebanking.model.users.User;

import java.util.List;
//users.csv
public class UserDAO implements DAO<User> {

    public UserDAO() {


    }

    @Override
    public boolean insert(User object) {
        return false;
    }

    @Override
    public boolean delete(User object) {
        return false;
    }

    @Override
    public User findById(String id) {
        return null;
    }

    @Override
    public List<User> getEntities() {
        return List.of();
    }
}
