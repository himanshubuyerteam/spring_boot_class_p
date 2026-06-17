package com.tutoraca.firstProject.controller;

import com.tutoraca.firstProject.dto.BookRideRequest;
import com.tutoraca.firstProject.dto.CreateDriverRequest;
import com.tutoraca.firstProject.dto.CreateRiderRequest;
import com.tutoraca.firstProject.model.Driver;
import com.tutoraca.firstProject.model.Ride;
import com.tutoraca.firstProject.model.Rider;
import com.tutoraca.firstProject.service.UberService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class UberController {

    private final UberService uberService;

    public UberController(UberService uberService) {
        this.uberService = uberService;
    }

    @PostMapping("/drivers")
    public Driver registerDriver(@RequestBody CreateDriverRequest request) {
        return uberService.registerDriver(request);
    }

    @PostMapping("/riders")
    public Rider registerRider(@RequestBody CreateRiderRequest request) {
        return uberService.registerRider(request);
    }

    @PostMapping("/rides/book")
    public Ride bookRide(@RequestBody BookRideRequest request) {
        return uberService.bookRide(request);
    }

    @PostMapping("/rides/{rideId}/allocate")
    public Ride allocateRide(@PathVariable Long rideId) {
        return uberService.allocateRide(rideId);
    }

    @GetMapping("/drivers/nearest")
    public Driver getNearestDriver(
            @RequestParam double latitude,
            @RequestParam double longitude
    ) {
        return uberService.getNearestDriver(latitude, longitude);
    }

    @GetMapping("/rides/{rideId}")
    public Ride getRide(@PathVariable Long rideId) {
        return uberService.getRide(rideId);
    }
}
