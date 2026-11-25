package tn.esprit.autoloc.dto;

import java.time.LocalDate;

public record ReservationWithContratRequestDTO(
        LocalDate dateDebut,
        LocalDate dateFin,
        Long idClient,
        Long idVehicule,
        LocalDate dateSignature
) {}