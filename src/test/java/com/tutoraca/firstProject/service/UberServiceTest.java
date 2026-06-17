package com.tutoraca.firstProject.service;

import com.tutoraca.firstProject.dto.BookRideRequest;
import com.tutoraca.firstProject.dto.CreateDriverRequest;
import com.tutoraca.firstProject.dto.CreateRiderRequest;
import com.tutoraca.firstProject.exception.BadRequestException;
import com.tutoraca.firstProject.exception.NotFoundException;
import com.tutoraca.firstProject.model.Driver;
import com.tutoraca.firstProject.model.DriverStatus;
import com.tutoraca.firstProject.model.Ride;
import com.tutoraca.firstProject.model.RideStatus;
import com.tutoraca.firstProject.model.Rider;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.ArgumentsProvider;
import org.junit.jupiter.params.provider.ArgumentsSource;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertIterableEquals;

class UberServiceTest {

    private UberService uberService;

    @BeforeEach
    void setUp() {
        uberService = new UberService();
    }

    @Test
    void shouldRegisterDriver() {
        Driver driver = uberService.registerDriver(new CreateDriverRequest("Aman", 12.90, 77.59));

        assertAll(
                () -> assertNotNull(driver.getId()),
                () -> assertEquals("Aman", driver.getName()),
                () -> assertEquals(DriverStatus.AVAILABLE, driver.getStatus()),
                () -> assertEquals(12.90, driver.getLocation().latitude()),
                () -> assertEquals(77.59, driver.getLocation().longitude())
        );
    }

    @Test
    void shouldRegisterRider() {
        Rider rider = uberService.registerRider(new CreateRiderRequest("Riya"));

        assertAll(
                () -> assertNotNull(rider.getId()),
                () -> assertEquals("Riya", rider.getName())
        );
    }

    @Test
    void shouldThrowWhenRegisteringDriverWithoutName() {
        BadRequestException exception = assertThrows(
                BadRequestException.class,
                () -> uberService.registerDriver(new CreateDriverRequest("   ", 12.90, 77.59))
        );

        assertEquals("Driver name is required", exception.getMessage());
    }

    @Test
    void shouldThrowWhenRegisteringRiderWithoutName() {
        BadRequestException exception = assertThrows(
                BadRequestException.class,
                () -> uberService.registerRider(new CreateRiderRequest(""))
        );

        assertEquals("Rider name is required", exception.getMessage());
    }

    @ParameterizedTest
    @CsvSource({
            "Aman,12.90,77.59",
            "Rohit,13.01,77.62",
            "Sara,12.88,77.55"
    })
    @DisplayName("should register drivers from csv input")
    void shouldRegisterDriversFromCsv(String name, double latitude, double longitude) {
        Driver driver = uberService.registerDriver(new CreateDriverRequest(name, latitude, longitude));

        assertAll(
                () -> assertEquals(name, driver.getName()),
                () -> assertEquals(latitude, driver.getLocation().latitude()),
                () -> assertEquals(longitude, driver.getLocation().longitude()),
                () -> assertTrue(driver.getId() > 0)
        );
    }

    @Test
    void shouldBookRideForExistingRider() {
        Rider rider = uberService.registerRider(new CreateRiderRequest("Riya"));

        Ride ride = uberService.bookRide(new BookRideRequest(rider.getId(), 12.90, 77.59, 12.95, 77.65));

        assertAll(
                () -> assertNotNull(ride.getId()),
                () -> assertEquals(rider.getId(), ride.getRiderId()),
                () -> assertEquals(RideStatus.REQUESTED, ride.getStatus()),
                () -> assertEquals(12.90, ride.getPickupLocation().latitude()),
                () -> assertEquals(77.65, ride.getDropLocation().longitude()),
                () -> assertNull(ride.getAllocatedDriverId())
        );
    }

    @Test
    void shouldThrowWhenBookingRideWithoutRiderId() {
        BadRequestException exception = assertThrows(
                BadRequestException.class,
                () -> uberService.bookRide(new BookRideRequest(null, 12.90, 77.59, 12.95, 77.65))
        );

        assertEquals("Rider id is required", exception.getMessage());
    }

    @Test
    void shouldThrowWhenBookingRideForUnknownRider() {
        NotFoundException exception = assertThrows(
                NotFoundException.class,
                () -> uberService.bookRide(new BookRideRequest(999L, 12.90, 77.59, 12.95, 77.65))
        );

        assertEquals("Rider not found: 999", exception.getMessage());
    }

    @Test
    void shouldAllocateRideToNearestAvailableDriver() {
        Rider rider = uberService.registerRider(new CreateRiderRequest("Riya"));
        uberService.registerDriver(new CreateDriverRequest("Far Driver", 12.98, 77.70));
        Driver nearestDriver = uberService.registerDriver(new CreateDriverRequest("Near Driver", 12.91, 77.60));
        Ride ride = uberService.bookRide(new BookRideRequest(rider.getId(), 12.90, 77.59, 12.95, 77.65));

        Ride allocatedRide = uberService.allocateRide(ride.getId());

        assertAll(
                () -> assertEquals(RideStatus.ALLOCATED, allocatedRide.getStatus()),
                () -> assertEquals(nearestDriver.getId(), allocatedRide.getAllocatedDriverId()),
                () -> assertNotEquals(999L, allocatedRide.getAllocatedDriverId())
        );
        Driver updatedDriver = uberService.getNearestDriver(12.98, 77.70);
        assertEquals("Far Driver", updatedDriver.getName());
    }

    @Test
    void shouldThrowWhenAllocatingUnknownRide() {
        NotFoundException exception = assertThrows(
                NotFoundException.class,
                () -> uberService.allocateRide(999L)
        );

        assertEquals("Ride not found: 999", exception.getMessage());
    }

    @Test
    void shouldThrowWhenAllocatingRideWithoutAvailableDrivers() {
        Rider rider = uberService.registerRider(new CreateRiderRequest("Riya"));
        Ride ride = uberService.bookRide(new BookRideRequest(rider.getId(), 12.90, 77.59, 12.95, 77.65));

        NotFoundException exception = assertThrows(
                NotFoundException.class,
                () -> uberService.allocateRide(ride.getId())
        );

        assertEquals("No available drivers found", exception.getMessage());
    }

    @Test
    void shouldThrowWhenAllocatingAlreadyAllocatedRide() {
        Rider rider = uberService.registerRider(new CreateRiderRequest("Riya"));
        uberService.registerDriver(new CreateDriverRequest("Near Driver", 12.91, 77.60));
        Ride ride = uberService.bookRide(new BookRideRequest(rider.getId(), 12.90, 77.59, 12.95, 77.65));
        uberService.allocateRide(ride.getId());

        BadRequestException exception = assertThrows(
                BadRequestException.class,
                () -> uberService.allocateRide(ride.getId())
        );

        assertEquals("Ride is already allocated", exception.getMessage());
    }

    @Test
    void shouldReturnNearestAvailableDriver() {
        uberService.registerDriver(new CreateDriverRequest("Far Driver", 13.00, 77.80));
        Driver nearestDriver = uberService.registerDriver(new CreateDriverRequest("Near Driver", 12.90, 77.60));

        Driver driver = uberService.getNearestDriver(12.91, 77.59);

        assertEquals(nearestDriver.getId(), driver.getId());
    }

    @Test
    void shouldThrowWhenNoNearestDriverAvailable() {
        NotFoundException exception = assertThrows(
                NotFoundException.class,
                () -> uberService.getNearestDriver(12.91, 77.59)
        );

        assertEquals("No available drivers found", exception.getMessage());
    }

    @Test
    void shouldNotThrowWhenFetchingKnownRide() {
        Rider rider = uberService.registerRider(new CreateRiderRequest("Riya"));
        Ride bookedRide = uberService.bookRide(new BookRideRequest(rider.getId(), 12.90, 77.59, 12.95, 77.65));

        assertDoesNotThrow(() -> uberService.getRide(bookedRide.getId()));
    }

    @Test
    void shouldGetRideById() {
        Rider rider = uberService.registerRider(new CreateRiderRequest("Riya"));
        Ride bookedRide = uberService.bookRide(new BookRideRequest(rider.getId(), 12.90, 77.59, 12.95, 77.65));

        Ride fetchedRide = uberService.getRide(bookedRide.getId());

        assertEquals(bookedRide.getId(), fetchedRide.getId());
    }

    @Test
    void shouldThrowWhenGettingUnknownRide() {
        NotFoundException exception = assertThrows(
                NotFoundException.class,
                () -> uberService.getRide(999L)
        );

        assertEquals("Ride not found: 999", exception.getMessage());
    }

    @Test
    void shouldPreserveDriverInsertionOrderInCollectedNames() {
        Driver firstDriver = uberService.registerDriver(new CreateDriverRequest("Aman", 12.90, 77.59));
        Driver secondDriver = uberService.registerDriver(new CreateDriverRequest("Rohit", 12.95, 77.65));

        List<String> actualNames = List.of(firstDriver.getName(), secondDriver.getName());

        assertIterableEquals(List.of("Aman", "Rohit"), actualNames);
    }

    @Test
    void shouldUpdateDriverAvailabilityAfterAllocation() {
        Rider rider = uberService.registerRider(new CreateRiderRequest("Riya"));
        Driver allocatedDriver = uberService.registerDriver(new CreateDriverRequest("Near Driver", 12.90, 77.59));
        Ride ride = uberService.bookRide(new BookRideRequest(rider.getId(), 12.90, 77.59, 12.95, 77.65));

        uberService.allocateRide(ride.getId());

        assertAll(
                () -> assertFalse(allocatedDriver.getStatus() == DriverStatus.AVAILABLE),
                () -> assertTrue(allocatedDriver.getStatus() == DriverStatus.ON_RIDE)
        );
    }

    @ParameterizedTest
    @ArgumentsSource(InvalidNameArgumentsProvider.class)
    @DisplayName("should reject invalid driver names from arguments source")
    void shouldRejectInvalidDriverNamesFromArgumentsSource(String invalidName) {
        BadRequestException exception = assertThrows(
                BadRequestException.class,
                () -> uberService.registerDriver(new CreateDriverRequest(invalidName, 12.90, 77.59))
        );

        assertEquals("Driver name is required", exception.getMessage());
    }

    static class InvalidNameArgumentsProvider implements ArgumentsProvider {

        @Override
        public Stream<? extends Arguments> provideArguments(ExtensionContext context) {
            return Stream.of(
                    Arguments.of(""),
                    Arguments.of(" "),
                    Arguments.of("   ")
            );
        }
    }
}
