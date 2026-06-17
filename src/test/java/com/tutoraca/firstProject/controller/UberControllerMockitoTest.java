package com.tutoraca.firstProject.controller;

import com.tutoraca.firstProject.dto.BookRideRequest;
import com.tutoraca.firstProject.dto.CreateDriverRequest;
import com.tutoraca.firstProject.dto.CreateRiderRequest;
import com.tutoraca.firstProject.model.Driver;
import com.tutoraca.firstProject.model.DriverStatus;
import com.tutoraca.firstProject.model.Location;
import com.tutoraca.firstProject.model.Ride;
import com.tutoraca.firstProject.model.RideStatus;
import com.tutoraca.firstProject.model.Rider;
import com.tutoraca.firstProject.service.UberService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UberControllerMockitoTest {

    @Mock
    private UberService uberService;

    @InjectMocks
    private UberController uberController;

    @Test
    void shouldRegisterDriverUsingMockedService() {
        CreateDriverRequest request = new CreateDriverRequest("Aman", 12.90, 77.59);
        Driver expectedDriver = new Driver(1L, "Aman", new Location(12.90, 77.59), DriverStatus.AVAILABLE);
        when(uberService.registerDriver(request)).thenReturn(expectedDriver);

        Driver actualDriver = uberController.registerDriver(request);

        assertAll(
                () -> assertEquals(expectedDriver.getId(), actualDriver.getId()),
                () -> assertEquals(expectedDriver.getName(), actualDriver.getName()),
                () -> assertEquals(expectedDriver.getStatus(), actualDriver.getStatus()),
                () -> assertNotEquals(expectedDriver.getName(),"HIMANSHU"),
                () -> assertNotNull(expectedDriver.getName())
        );
        verify(uberService, times(1)).registerDriver(request);
    }

    @Test
    void shouldRegisterRiderUsingMockedService() {
        CreateRiderRequest request = new CreateRiderRequest("Riya");
        Rider expectedRider = new Rider(1L, "Riya");
        when(uberService.registerRider(request)).thenReturn(expectedRider);

        Rider actualRider = uberController.registerRider(request);

        assertAll(
                () -> assertEquals(expectedRider.getId(), actualRider.getId()),
                () -> assertEquals(expectedRider.getName(), actualRider.getName()),
                () -> assertEquals(request.name(), actualRider.getName())
        );
        verify(uberService).registerRider(request);
    }

    @Test
    void shouldBookAndAllocateRideUsingMockedService() {
        BookRideRequest request = new BookRideRequest(1L, 12.90, 77.59,
                                                        12.95, 77.65);
        Ride requestedRide = new Ride(1L, 1L, new Location(12.90, 77.59),
                                        new Location(12.95, 77.65), RideStatus.REQUESTED);
        Ride allocatedRide = new Ride(1L, 1L, new Location(12.90, 77.59),
                                        new Location(12.95, 77.65), RideStatus.ALLOCATED);
        allocatedRide.setAllocatedDriverId(10L);

        when(uberService.bookRide(request)).thenReturn(requestedRide);
        when(uberService.allocateRide(1L)).thenReturn(allocatedRide);

        Ride bookedRide = uberController.bookRide(request);
        Ride actualAllocatedRide = uberController.allocateRide(1L);

        assertAll(
                () -> assertEquals(RideStatus.REQUESTED, bookedRide.getStatus()),
                () -> assertEquals(RideStatus.ALLOCATED, actualAllocatedRide.getStatus()),
                () -> assertEquals(10L, actualAllocatedRide.getAllocatedDriverId())
        );
        verify(uberService).bookRide(request);
        verify(uberService).allocateRide(1L);
    }

    @Test
    void shouldReturnNearestDriverUsingMockedService() {
        Driver expectedDriver = new Driver(2L, "Near Driver", new Location(12.91, 77.60), DriverStatus.AVAILABLE);
        when(uberService.getNearestDriver(12.91, 77.59)).thenReturn(expectedDriver);

        Driver actualDriver = uberController.getNearestDriver(12.91, 77.59);

        assertEquals("Near Driver", actualDriver.getName());
        verify(uberService).getNearestDriver(12.91, 77.59);
    }
}
