package com.app.model;

import java.util.List;

public interface DeviceDAO {
    void insert(Device data) throws Exception;
    void update(Device data) throws Exception;
    void delete(long id) throws Exception;
    Device findById(long id) throws Exception;
    List<Device> findAll() throws Exception;
}