package dto;

import domain.Specialization;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record MechanicRequest(@NotBlank String name, @NotNull Specialization specialization) {
}
