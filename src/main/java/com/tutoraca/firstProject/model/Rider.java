package com.tutoraca.firstProject.model;

public class Rider {

    private final Long id;
    private final String name;

    public Rider(Long id, String name) {
        this.id = id;
        this.name = name;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }
}
