package dto;

import domain.Specialization;

import java.util.UUID;

public record MechanicResponse(UUID id, String name, Specialization specialization) {
}
