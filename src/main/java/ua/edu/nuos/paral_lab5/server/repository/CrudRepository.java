package ua.edu.nuos.paral_lab5.server.repository;

import java.util.List;

public interface CrudRepository<T, ID> {
    T findById(ID id);
    List<T> findAll();
    T save(T entity);
    boolean update(T entity);
    boolean deleteById(ID id);
}
