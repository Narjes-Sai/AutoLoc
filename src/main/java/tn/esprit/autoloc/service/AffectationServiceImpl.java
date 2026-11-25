package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.domain.Maintenance;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.dto.ContratDTO;
import tn.esprit.autoloc.dto.ReservationResponseDTO;
import tn.esprit.autoloc.dto.ReservationWithContratRequestDTO;
import tn.esprit.autoloc.dto.VehiculeDTO;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.mapper.ContratMapper;
import tn.esprit.autoloc.mapper.ReservationMapper;
import tn.esprit.autoloc.mapper.VehiculeMapper;
import tn.esprit.autoloc.repository.IClientRepository;
import tn.esprit.autoloc.repository.IContratRepository;
import tn.esprit.autoloc.repository.IEquipementRepository;
import tn.esprit.autoloc.repository.IMaintenanceRepository;
import tn.esprit.autoloc.repository.IReservationRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class AffectationServiceImpl implements IAffectationService {

    private final IReservationRepository reservationRepository;
    private final IClientRepository clientRepository;
    private final IVehiculeRepository vehiculeRepository;
    private final IEquipementRepository equipementRepository;
    private final IMaintenanceRepository maintenanceRepository;
    private final IContratRepository contratRepository;

    private final ReservationMapper reservationMapper;
    private final VehiculeMapper vehiculeMapper;
    private final ContratMapper contratMapper;

    @Override
    public ReservationResponseDTO affecterReservationAClient(Long idReservation, String nom, String prenom) {
        Reservation reservation = reservationRepository.findById(idReservation)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", idReservation));
        Client client = clientRepository.findFirstByNomIgnoreCaseAndPrenomIgnoreCase(nom, prenom)
                .orElseThrow(() -> new ResourceNotFoundException("Client introuvable : " + nom + " " + prenom));

        reservation.setClient(client);
        return reservationMapper.toResponse(reservationRepository.save(reservation));
    }

    @Override
    public VehiculeDTO affecterVehiculeAEquipement(Long idVehicule, Long idEquipement) {
        Vehicule vehicule = vehiculeRepository.findById(idVehicule)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicule", idVehicule));
        Equipement equipement = equipementRepository.findById(idEquipement)
                .orElseThrow(() -> new ResourceNotFoundException("Equipement", idEquipement));

        if (vehicule.getEquipements().contains(equipement)) {
            throw new IllegalArgumentException("Cet équipement est déjà affecté à ce véhicule");
        }
        vehicule.getEquipements().add(equipement);
        equipement.getVehicules().add(vehicule);

        return vehiculeMapper.toResponse(vehiculeRepository.save(vehicule));
    }

    @Override
    public VehiculeDTO affecterMaintenanceAvehicule(String description, String immatriculation) {
        Vehicule vehicule = vehiculeRepository.findByImmatriculation(immatriculation)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Vehicule introuvable avec l'immatriculation " + immatriculation));

        Maintenance maintenance = new Maintenance();
        maintenance.setDescription(description);
        maintenance.setDateDebut(LocalDate.now());
        maintenance.setVehicule(vehicule);
        maintenanceRepository.save(maintenance);

        vehicule.getMaintenances().add(maintenance);
        return vehiculeMapper.toResponse(vehicule);
    }

    @Override
    public ContratDTO affecterContratAReservation(LocalDate dateSignature, LocalDate dateDebut, LocalDate dateFin) {
        verifierDates(dateDebut, dateFin);

        List<Reservation> candidates = reservationRepository.findSansContrat(dateDebut, dateFin);
        if (candidates.isEmpty()) {
            throw new ResourceNotFoundException(
                    "Aucune réservation sans contrat trouvée pour " + dateDebut + " -> " + dateFin);
        }

        Contrat contrat = construireContrat(dateSignature, candidates.get(0));
        return contratMapper.toResponse(contratRepository.save(contrat));
    }

    @Override
    public ReservationResponseDTO creerReservationEtContratAssocie(ReservationWithContratRequestDTO requestDTO) {
        verifierDates(requestDTO.dateDebut(), requestDTO.dateFin());

        Client client = clientRepository.findById(requestDTO.idClient())
                .orElseThrow(() -> new ResourceNotFoundException("Client", requestDTO.idClient()));
        Vehicule vehicule = vehiculeRepository.findById(requestDTO.idVehicule())
                .orElseThrow(() -> new ResourceNotFoundException("Vehicule", requestDTO.idVehicule()));

        Reservation reservation = new Reservation();
        reservation.setDateDebut(requestDTO.dateDebut());
        reservation.setDateFin(requestDTO.dateFin());
        reservation.setStatut(StatutReservation.CONFIRMEE); // adapter à votre enum
        reservation.setClient(client);
        reservation.setVehicule(vehicule);
        reservation = reservationRepository.save(reservation);

        Contrat contrat = construireContrat(requestDTO.dateSignature(), reservation);
        contratRepository.save(contrat);
        reservation.setContrat(contrat);

        return reservationMapper.toResponse(reservation);
    }

    private void verifierDates(LocalDate debut, LocalDate fin) {
        if (debut == null || fin == null) {
            throw new IllegalArgumentException("Les dates de début et de fin sont obligatoires");
        }
        if (fin.isBefore(debut)) {
            throw new IllegalArgumentException("La date de fin doit être postérieure à la date de début");
        }
    }

    private Contrat construireContrat(LocalDate dateSignature, Reservation reservation) {
        long jours = Math.max(1, ChronoUnit.DAYS.between(reservation.getDateDebut(), reservation.getDateFin()));
        BigDecimal montant = reservation.getVehicule().getTarifJournalier().multiply(BigDecimal.valueOf(jours));

        Contrat contrat = new Contrat();
        contrat.setDateSignature(dateSignature != null ? dateSignature : LocalDate.now());
        contrat.setMontantTotal(montant);
        contrat.setValide(true);
        contrat.setReservation(reservation);
        return contrat;
    }
}