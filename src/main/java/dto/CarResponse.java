package dto;

import java.util.UUID;

public record CarResponse(UUID id, String vin, String brand, String model, int year, UUID ownerId) {
}
