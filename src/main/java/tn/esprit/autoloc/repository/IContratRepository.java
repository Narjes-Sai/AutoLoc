package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.dto.AgenceRevenueDTO;

import java.time.LocalDate;
import java.util.List;

public interface IContratRepository extends JpaRepository<Contrat, Long> {

    // Requête keyword : contrats d'un client identifié par son nom et prénom.
    List<Contrat> findByReservationClientNomIgnoreCaseAndReservationClientPrenomIgnoreCase(
            String nom, String prenom);

    @Query("""
            select c from Contrat c
            join c.reservation r
            where r.dateFin >= :dateDebut and r.dateFin < :dateFin
            """)
    List<Contrat> findExpiringBetween(@Param("dateDebut") LocalDate dateDebut,
                                      @Param("dateFin") LocalDate dateFin);

    @Query("""
            select new tn.esprit.autoloc.dto.AgenceRevenueDTO(
                a.idAgence, a.nom, sum(c.montantTotal))
            from Contrat c
            join c.reservation r
            join r.vehicule v
            join v.agence a
            group by a.idAgence, a.nom
            order by sum(c.montantTotal) desc
            """)
    List<AgenceRevenueDTO> findRevenueByAgence();
}