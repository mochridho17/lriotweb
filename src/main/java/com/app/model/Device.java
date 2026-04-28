package com.app.model;

import java.sql.Timestamp;

public class Device {
    private long id;
    private String name;
    private String ip;
    private int port;
    private String status;
    private Timestamp createdAt;
    private Timestamp updatedAt;

    // Constructor kosong
    public Device() {}

    // Constructor dengan parameter (tanpa createdAt/updatedAt, biasanya auto generated)
    public Device(String name, String ip, int port, String status) {
        this.name = name;
        this.ip = ip;
        this.port = port;
        this.status = status;
    }

    // Constructor lengkap
    public Device(long id, String name, String ip, int port, String status, Timestamp createdAt, Timestamp updatedAt) {
        this.id = id;
        this.name = name;
        this.ip = ip;
        this.port = port;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    // Getter & Setter
    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getIp() {
        return ip;
    }

    public void setIp(String ip) {
        this.ip = ip;
    }

    public int getPort() {
        return port;
    }

    public void setPort(int port) {
        this.port = port;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public Timestamp getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Timestamp updatedAt) {
        this.updatedAt = updatedAt;
    }
}