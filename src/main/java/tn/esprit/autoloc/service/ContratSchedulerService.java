package tn.esprit.autoloc.service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.repository.IContratRepository;

@Service
@RequiredArgsConstructor
@Slf4j
public class ContratSchedulerService {

    private static final ZoneId ZONE_TUNIS = ZoneId.of("Africa/Tunis");

    private final IContratRepository contratRepository;

    @Scheduled(cron = "0 0 7 * * MON-FRI", zone = "Africa/Tunis")
    @Transactional(readOnly = true)
    public void identifierContratsBientotEchus() {
        LocalDate aujourdHui = LocalDate.now(ZONE_TUNIS);
        var contrats = contratRepository.findExpiringBetween(aujourdHui, aujourdHui.plusDays(2));

        if (contrats.isEmpty()) {
            log.info("Aucun contrat n'arrive a echeance dans les prochaines 48 heures.");
            return;
        }

        String echeances = contrats.stream()
                .map(this::formatEcheance)
                .collect(Collectors.joining(", "));
        log.info("Contrats arrivant a echeance dans les prochaines 48 heures : {}", echeances);
    }

    private String formatEcheance(Contrat contrat) {
        return "contrat " + contrat.getIdContrat()
                + " (reservation " + contrat.getReservation().getIdReservation()
                + ", fin " + contrat.getReservation().getDateFin() + ")";
    }
}
