package com.app.model;

import java.util.List;

public interface EmployeeDAO {
    void insert(Employee data) throws Exception;
    void update(Employee data) throws Exception;
    void delete(long id) throws Exception;
    Employee findById(long id) throws Exception;
    List<Employee> findAll() throws Exception;
    List<Employee> findAll(String factoryCode) throws Exception; 
    List<Employee> findPaginated(int start, int length, String search, String orderColumn, String orderDir) throws Exception;
    long countTotal(String search) throws Exception;
    void updateFactoryCodeBatch(List<Long> ids, String factoryCode) throws Exception;
    List<String> findDistinctFactoryCodes() throws Exception;
    List<Employee> findPaginated(int start, int length, String search, String orderColumn, String orderDir, String factoryCode) throws Exception;
    long countTotal(String search, String factoryCode) throws Exception;
    
}