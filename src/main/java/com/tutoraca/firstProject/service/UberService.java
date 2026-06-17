package com.tutoraca.firstProject.service;

import com.tutoraca.firstProject.dto.BookRideRequest;
import com.tutoraca.firstProject.dto.CreateDriverRequest;
import com.tutoraca.firstProject.dto.CreateRiderRequest;
import com.tutoraca.firstProject.exception.BadRequestException;
import com.tutoraca.firstProject.exception.NotFoundException;
import com.tutoraca.firstProject.model.Driver;
import com.tutoraca.firstProject.model.DriverStatus;
import com.tutoraca.firstProject.model.Location;
import com.tutoraca.firstProject.model.Ride;
import com.tutoraca.firstProject.model.RideStatus;
import com.tutoraca.firstProject.model.Rider;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class UberService {

    private final AtomicLong driverIdGenerator = new AtomicLong(1);
    private final AtomicLong riderIdGenerator = new AtomicLong(1);
    private final AtomicLong rideIdGenerator = new AtomicLong(1);
    private final Map<Long, Driver> drivers = new LinkedHashMap<>();
    private final Map<Long, Rider> riders = new LinkedHashMap<>();
    private final Map<Long, Ride> rides = new LinkedHashMap<>();

    public Driver registerDriver(CreateDriverRequest request) {
        validateName(request.name(), "Driver");
        Driver driver = new Driver(
                driverIdGenerator.getAndIncrement(),
                request.name(),
                new Location(request.latitude(), request.longitude()),
                DriverStatus.AVAILABLE
        );
        drivers.put(driver.getId(), driver);
        return driver;
    }

    public Rider registerRider(CreateRiderRequest request) {
        validateName(request.name(), "Rider");
        Rider rider = new Rider(riderIdGenerator.getAndIncrement(), request.name());
        riders.put(rider.getId(), rider);
        return rider;
    }

    public Ride bookRide(BookRideRequest request) {
        if (request.riderId() == null) {
            throw new BadRequestException("Rider id is required");
        }
        validateRiderExists(request.riderId());

        Ride ride = new Ride(
                rideIdGenerator.getAndIncrement(),
                request.riderId(),
                new Location(request.pickupLatitude(), request.pickupLongitude()),
                new Location(request.dropLatitude(), request.dropLongitude()),
                RideStatus.REQUESTED
        );
        rides.put(ride.getId(), ride);
        return ride;
    }

    public Ride allocateRide(Long rideId) {
        Ride ride = getRide(rideId);
        if (ride.getStatus() == RideStatus.ALLOCATED) {
            throw new BadRequestException("Ride is already allocated");
        }

        Driver nearestDriver = findNearestAvailableDriver(
                ride.getPickupLocation().latitude(),
                ride.getPickupLocation().longitude()
        ).orElseThrow(() -> new NotFoundException("No available drivers found"));

        nearestDriver.setStatus(DriverStatus.ON_RIDE);
        nearestDriver.setLocation(ride.getPickupLocation());
        ride.setAllocatedDriverId(nearestDriver.getId());
        ride.setStatus(RideStatus.ALLOCATED);
        return ride;
    }

    public Driver getNearestDriver(double latitude, double longitude) {
        return findNearestAvailableDriver(latitude, longitude)
                .orElseThrow(() -> new NotFoundException("No available drivers found"));
    }

    public Ride getRide(Long rideId) {
        Ride ride = rides.get(rideId);
        if (ride == null) {
            throw new NotFoundException("Ride not found: " + rideId);
        }
        return ride;
    }

    private void validateRiderExists(Long riderId) {
        if (!riders.containsKey(riderId)) {
            throw new NotFoundException("Rider not found: " + riderId);
        }
    }

    private void validateName(String name, String entity) {
        if (name == null || name.isBlank()) {
            throw new BadRequestException(entity + " name is required");
        }
    }

    private Optional<Driver> findNearestAvailableDriver(double latitude, double longitude) {
        Location target = new Location(latitude, longitude);
        return drivers.values().stream()
                .filter(driver -> driver.getStatus() == DriverStatus.AVAILABLE)
                .min(Comparator.comparingDouble(driver -> distance(driver.getLocation(), target)));
    }

    double distance(Location source, Location target) {
        double latDiff = source.latitude() - target.latitude();
        double lonDiff = source.longitude() - target.longitude();
        return Math.sqrt((latDiff * latDiff) + (lonDiff * lonDiff));
    }
}
