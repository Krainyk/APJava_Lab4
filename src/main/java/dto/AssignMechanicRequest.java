package dto;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record AssignMechanicRequest(@NotNull UUID mechanicId) {
}
