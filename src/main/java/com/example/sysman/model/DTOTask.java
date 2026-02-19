package com.example.sysman.model;


public class DTOTask {
    private String title;
    private String description;
    private Integer completed;


    public DTOTask(Integer completed, String description, String title) {
        this.completed = completed;
        this.description = description;
        this.title = title;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getCompleted() {
        return completed;
    }

    public void setCompleted(Integer completed) {
        this.completed = completed;
    }
}
