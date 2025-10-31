package ebanking.model.dao;

import java.util.List;

/// @param <T> Type of the entity
/// @param <K> Type of the key
public interface DAO<T, K> {
    // file related
    void load();
    void save();

    // memory related
    void insert(T entity);
    void remove (T entity);
    T getEntity(K key);
    List<T> getEntities();
}
