package tn.esprit.autoloc.service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.repository.IReservationRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;

@Service
@RequiredArgsConstructor
@Slf4j
public class VehiculeSchedulerService {

    private static final ZoneId ZONE_TUNIS = ZoneId.of("Africa/Tunis");

    private final IReservationRepository reservationRepository;
    private final IVehiculeRepository vehiculeRepository;

    @Scheduled(cron = "0 0 1 * * *", zone = "Africa/Tunis")
    @Transactional
    public void terminerLocationsEchues() {
        LocalDate aujourdHui = LocalDate.now(ZONE_TUNIS);
        List<Reservation> reservationsEchues = reservationRepository.findByDateFinBeforeAndStatut(
                aujourdHui, StatutReservation.CONFIRMEE);
        List<Vehicule> vehiculesModifies = new ArrayList<>();

        for (Reservation reservation : reservationsEchues) {
            reservation.setStatut(StatutReservation.TERMINEE);

            Vehicule vehicule = reservation.getVehicule();
            if (vehicule.getStatut() != StatutVehicule.MAINTENANCE
                    && !reservationRepository
                    .existsByVehiculeAndStatutAndDateDebutLessThanEqualAndDateFinGreaterThanEqual(
                            vehicule, StatutReservation.CONFIRMEE, aujourdHui, aujourdHui)) {
                vehicule.setStatut(StatutVehicule.DISPONIBLE);
                vehiculesModifies.add(vehicule);
            }
        }

        reservationRepository.saveAll(reservationsEchues);
        vehiculeRepository.saveAll(vehiculesModifies);
        if (!reservationsEchues.isEmpty()) {
            log.info("{} location(s) terminee(s); {} vehicule(s) rendu(s) disponible(s).",
                    reservationsEchues.size(), vehiculesModifies.size());
        }
    }
}
