package org.example.model;

import java.util.Date;

public class TaskFactory {
    private int currentId;

    public TaskFactory(int lastId) {
        this.currentId = lastId;
    }

    public Task createTask(String description, String status, String createdAt) {
        return new Task(++currentId, description, status, createdAt);
    }

    public int getCurrentId() {
        return currentId;
    }
}
