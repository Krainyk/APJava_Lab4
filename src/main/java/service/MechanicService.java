package service;

import domain.Mechanic;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import repository.MechanicRepository;

import java.util.UUID;

@Service
public class MechanicService {
    private final MechanicRepository repository;

    public MechanicService(MechanicRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public Mechanic registerMechanic(Mechanic mechanic) {
        if (mechanic == null) {
            throw new IllegalArgumentException("Mechanic cannot be null");
        }
        return repository.save(mechanic);
    }

    @Transactional(readOnly = true)
    public Mechanic getMechanic(UUID id) {
        return repository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("Mechanic not found: " + id));
    }
}
