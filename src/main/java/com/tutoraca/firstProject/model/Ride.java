package com.tutoraca.firstProject.model;

public class Ride {

    private final Long id;
    private final Long riderId;
    private final Location pickupLocation;
    private final Location dropLocation;
    private RideStatus status;
    private Long allocatedDriverId;

    public Ride(Long id, Long riderId, Location pickupLocation, Location dropLocation, RideStatus status) {
        this.id = id;
        this.riderId = riderId;
        this.pickupLocation = pickupLocation;
        this.dropLocation = dropLocation;
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public Long getRiderId() {
        return riderId;
    }

    public Location getPickupLocation() {
        return pickupLocation;
    }

    public Location getDropLocation() {
        return dropLocation;
    }

    public RideStatus getStatus() {
        return status;
    }

    public void setStatus(RideStatus status) {
        this.status = status;
    }

    public Long getAllocatedDriverId() {
        return allocatedDriverId;
    }

    public void setAllocatedDriverId(Long allocatedDriverId) {
        this.allocatedDriverId = allocatedDriverId;
    }
}
