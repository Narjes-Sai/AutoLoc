package tn.esprit.autoloc.repository;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.domain.Vehicule;

import java.time.LocalDate;
import java.util.List;

public interface IReservationRepository extends JpaRepository<Reservation, Long> {

    // Requête keyword demandée : filtres, période et tri décroissant sur dateFin.
    List<Reservation> findByClientIdClientAndVehiculeIdVehiculeAndDateFinBetweenOrderByDateFinDesc(
            Long idClient, Long idVehicule, LocalDate dateDebut, LocalDate dateFin);

    @Query("""
            select r.client
            from Reservation r
            group by r.client
            order by count(r) desc
            """)
    List<Client> findTop5ClientsByReservationCount(Pageable pageable);

    @Query("""
            select r from Reservation r
            where r.dateDebut = :dateDebut and r.dateFin = :dateFin
              and not exists (select c from Contrat c where c.reservation = r)
            """)
    List<Reservation> findSansContrat(@Param("dateDebut") LocalDate dateDebut,
                                      @Param("dateFin") LocalDate dateFin);

    List<Reservation> findByDateFinBeforeAndStatut(LocalDate dateFin, StatutReservation statut);

    boolean existsByVehiculeAndStatutAndDateDebutLessThanEqualAndDateFinGreaterThanEqual(
            Vehicule vehicule,
            StatutReservation statut,
            LocalDate dateDebut,
            LocalDate dateFin);
}