package com.app.model;

import java.util.List;

public interface FactoryDAO {
    void insert(Factory data) throws Exception;
    void update(Factory data) throws Exception;
    void delete(long id) throws Exception;
    Factory findById(long id) throws Exception;
    List<Factory> findAll() throws Exception;
}