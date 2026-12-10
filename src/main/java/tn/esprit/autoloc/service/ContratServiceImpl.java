package tn.esprit.autoloc.service;

import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.dto.AgenceRevenueDTO;
import tn.esprit.autoloc.dto.ContratRequestDTO;
import tn.esprit.autoloc.dto.ContratDTO;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.mapper.ContratMapper;
import tn.esprit.autoloc.repository.IContratRepository;
import tn.esprit.autoloc.repository.IReservationRepository;

@Service
@RequiredArgsConstructor
@Transactional
public class ContratServiceImpl implements IContratService {

    private final IContratRepository contratRepository;
    private final IReservationRepository reservationRepository;
    private final ContratMapper contratMapper;

    @Override
    public ContratDTO create(ContratRequestDTO dto) {
        Contrat contrat = contratMapper.toEntity(dto);
        contrat.setReservation(trouverReservation(dto.idReservation()));
        return contratMapper.toResponse(contratRepository.save(contrat));
    }

    @Override
    @Transactional(readOnly = true)
    public ContratDTO findById(Long id) {
        return contratMapper.toResponse(trouver(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ContratDTO> findAll() {
        return contratRepository.findAll().stream().map(contratMapper::toResponse).toList();
    }

    @Override
    public ContratDTO update(Long id, ContratRequestDTO dto) {
        Contrat existant = trouver(id);
        contratMapper.updateEntity(existant, dto);
        existant.setReservation(trouverReservation(dto.idReservation()));
        return contratMapper.toResponse(contratRepository.save(existant));
    }

    @Override
    public void deleteById(Long id) {
        if (!contratRepository.existsById(id)) {
            throw new ResourceNotFoundException("Contrat", id);
        }
        contratRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ContratDTO> findByClientNomPrenom(String nom, String prenom) {
        return contratRepository.findByReservationClientNomIgnoreCaseAndReservationClientPrenomIgnoreCase(nom, prenom)
                .stream().map(contratMapper::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ContratDTO> findExpiringBetween(LocalDate dateDebut, LocalDate dateFin) {
        return contratRepository.findExpiringBetween(dateDebut, dateFin)
                .stream().map(contratMapper::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AgenceRevenueDTO> findRevenueByAgence() {
        return contratRepository.findRevenueByAgence();
    }

    private Contrat trouver(Long id) {
        return contratRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Contrat", id));
    }

    private Reservation trouverReservation(Long idReservation) {
        if (idReservation == null) {
            return null;
        }
        return reservationRepository.findById(idReservation)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", idReservation));
    }
}