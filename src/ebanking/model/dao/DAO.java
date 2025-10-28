package ebanking.model.dao;

import java.util.List;

public interface DAO<T> {
    boolean insert(T object);
    boolean delete(T object);
    T findById(String id);
    List<T> getEntities();
}
