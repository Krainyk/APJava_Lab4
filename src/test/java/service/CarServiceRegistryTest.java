package service;

import domain.Car;
import domain.Client;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import repository.CarRepository;
import repository.ClientRepository;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@Tag("unit")
class CarServiceRegistryTest {
    private ClientRepository clientRepository;
    private CarRepository carRepository;
    private CarServiceRegistry registry;

    @BeforeEach
    void setUp() {
        clientRepository = mock(ClientRepository.class);
        carRepository = mock(CarRepository.class);
        registry = new CarServiceRegistry(clientRepository, carRepository);
    }

    @Test
    void shouldRejectNullClientRepository() {
        IllegalArgumentException exception =
                assertThrows(IllegalArgumentException.class,
                        () -> new CarServiceRegistry(null, carRepository));
        assertFalse(exception.getMessage().isBlank());
    }

    @Test
    void shouldRejectNullCarRepository() {
        IllegalArgumentException exception =
                assertThrows(IllegalArgumentException.class,
                        () -> new CarServiceRegistry(clientRepository, null));
        assertFalse(exception.getMessage().isBlank());
    }

    @Test
    void shouldRegisterClientAndSaveOnce() {
        Client client = new Client("Ivan", "+380501112233");
        assertSame(client, registry.registerClient(client));
        verify(clientRepository, times(1)).save(client);
    }

    @Test
    void shouldRegisterCarWhenOwnerRegisteredAndVinFree() {
        Client owner = new Client("Ivan", "+380501112233");
        Car car = new Car("ABC", "Toyota", "Corolla", 2020, owner);
        when(clientRepository.findById(owner.getId())).thenReturn(Optional.of(owner));
        when(carRepository.existsByVin("ABC")).thenReturn(false);
        assertSame(car, registry.registerCar(car));
        verify(carRepository).save(car);
    }

    @Test
    void shouldRejectUnregisteredOwnerAndNeverSave() {
        Client owner = new Client("Ivan", "+380501112233");
        Car car = new Car("ABC", "Toyota", "Corolla", 2020, owner);
        when(clientRepository.findById(owner.getId())).thenReturn(Optional.empty());
        IllegalStateException exception =
                assertThrows(IllegalStateException.class, () -> registry.registerCar(car));
        assertFalse(exception.getMessage().isBlank());
        verify(carRepository, never()).save(any());
    }

    @Test
    void shouldRejectDuplicateVinAndNeverSave() {
        Client owner = new Client("Ivan", "+380501112233");
        Car car = new Car("ABC", "Toyota", "Corolla", 2020, owner);
        when(clientRepository.findById(owner.getId())).thenReturn(Optional.of(owner));
        when(carRepository.existsByVin("ABC")).thenReturn(true);
        IllegalStateException exception =
                assertThrows(IllegalStateException.class, () -> registry.registerCar(car));
        assertFalse(exception.getMessage().isBlank());
        verify(carRepository, never()).save(any());
    }

    @Test
    void shouldThrowWhenClientMissing() {
        UUID id = UUID.randomUUID();
        when(clientRepository.findById(id)).thenReturn(Optional.empty());
        IllegalArgumentException exception =
                assertThrows(IllegalArgumentException.class, () -> registry.getClient(id));
        assertFalse(exception.getMessage().isBlank());
    }

    @Test
    void shouldThrowWhenCarMissing() {
        when(carRepository.findByVin("missing")).thenReturn(Optional.empty());
        IllegalArgumentException exception =
                assertThrows(IllegalArgumentException.class, () -> registry.getCar("missing"));
        assertFalse(exception.getMessage().isBlank());
    }
}
