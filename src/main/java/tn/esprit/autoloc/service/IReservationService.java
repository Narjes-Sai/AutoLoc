package tn.esprit.autoloc.service;

import java.time.LocalDate;
import java.util.List;
import tn.esprit.autoloc.dto.ClientResponseDTO;
import tn.esprit.autoloc.dto.ReservationRequestDTO;
import tn.esprit.autoloc.dto.ReservationResponseDTO;

public interface IReservationService {
    ReservationResponseDTO create(ReservationRequestDTO dto);
    ReservationResponseDTO findById(Long id);
    List<ReservationResponseDTO> findAll();
    ReservationResponseDTO update(Long id, ReservationRequestDTO dto);
    void deleteById(Long id);
    List<ReservationResponseDTO> findByClientAndVehicleBetweenDates(Long idClient, Long idVehicule, LocalDate dateDebut, LocalDate dateFin);
    List<ClientResponseDTO> findTop5Clients();
}