package br.com.bbts.gpe.gpe_backend.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ComiteParticipanteRequestDTO(
        @NotBlank @Size(max = 200) String nome,
        @NotBlank @Size(max = 150) String cargo,
        @Email @Size(max = 254) String email) {
}
