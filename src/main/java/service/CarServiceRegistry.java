package service;

import domain.Car;
import domain.Client;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import repository.CarRepository;
import repository.ClientRepository;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
public class CarServiceRegistry {
    private final ClientRepository clientRepository;
    private final CarRepository carRepository;

    public CarServiceRegistry(ClientRepository clientRepository, CarRepository carRepository) {
        if (clientRepository == null) {
            throw new IllegalArgumentException("Client repository cannot be null");
        }
        if (carRepository == null) {
            throw new IllegalArgumentException("Car repository cannot be null");
        }
        this.clientRepository = clientRepository;
        this.carRepository = carRepository;
    }

    @Transactional
    public Client registerClient(Client client) {
        if (client == null) {
            throw new IllegalArgumentException("Client cannot be null");
        }
        clientRepository.save(client);
        return client;
    }

    @Transactional
    public Car registerCar(Car car) {
        if (car == null) {
            throw new IllegalArgumentException("Car cannot be null");
        }
        if (findClient(car.getOwner().getId()) == null) {
            throw new IllegalStateException("Car owner is not registered");
        }
        if (carRepository.existsByVin(car.getVinCode())) {
            throw new IllegalStateException("A car with this VIN is already registered: " + car.getVinCode());
        }
        carRepository.save(car);
        return car;
    }

    @Transactional(readOnly = true)
    public Client getClient(UUID id) {
        Client client = findClient(id);
        if (client == null) {
            throw new ResourceNotFoundException("Client not found: " + id);
        }
        return client;
    }

    @Transactional(readOnly = true)
    public Car getCar(UUID id) {
        return carRepository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("Car not found: " + id));
    }

    @Transactional(readOnly = true)
    public Car getCar(String vin) {
        String normalized = normalizeVin(vin);
        return carRepository.findByVin(normalized).orElseThrow(
                () -> new ResourceNotFoundException("Car not found: " + vin));
    }

    @Transactional(readOnly = true)
    public List<Client> getAllClients() {
        return clientRepository.findAll().stream().toList();
    }

    @Transactional(readOnly = true)
    public List<Car> getAllCars() {
        return carRepository.findAll().stream().toList();
    }

    private Client findClient(UUID id) {
        return id == null ? null : clientRepository.findById(id).orElse(null);
    }

    private String normalizeVin(String vin) {
        if (vin == null || vin.isBlank()) {
            return "";
        }
        return vin.trim().toUpperCase(Locale.ROOT);
    }
}
