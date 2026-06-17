package com.tutoraca.firstProject.model;

public class Driver {

    private final Long id;
    private final String name;
    private Location location;
    private DriverStatus status;

    public Driver(Long id, String name, Location location, DriverStatus status) {
        this.id = id;
        this.name = name;
        this.location = location;
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Location getLocation() {
        return location;
    }

    public void setLocation(Location location) {
        this.location = location;
    }

    public DriverStatus getStatus() {
        return status;
    }

    public void setStatus(DriverStatus status) {
        this.status = status;
    }
}
