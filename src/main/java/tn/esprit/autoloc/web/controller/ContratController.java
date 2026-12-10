package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.dto.AgenceRevenueDTO;
import tn.esprit.autoloc.dto.ContratRequestDTO;
import tn.esprit.autoloc.dto.ContratDTO;
import tn.esprit.autoloc.service.IContratService;

@RestController
@RequestMapping("/contrats")
@RequiredArgsConstructor
@Tag(name = "Contrats", description = "Gestion des contrats")
public class ContratController {

    private final IContratService contratService;

    @Operation(summary = "Lister les contrats")
    @GetMapping
    public List<ContratDTO> findAll() {
        return contratService.findAll();
    }

    @Operation(summary = "Consulter un contrat")
    @GetMapping("/{id}")
    public ContratDTO findById(@PathVariable Long id) {
        return contratService.findById(id);
    }

    @Operation(summary = "Créer un contrat")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ContratDTO create(@Valid @RequestBody ContratRequestDTO dto) {
        return contratService.create(dto);
    }

    @Operation(summary = "Modifier un contrat")
    @PutMapping("/{id}")
    public ContratDTO update(@PathVariable Long id, @Valid @RequestBody ContratRequestDTO dto) {
        return contratService.update(id, dto);
    }

    @Operation(summary = "Supprimer un contrat")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@PathVariable Long id) {
        contratService.deleteById(id);
    }

    @Operation(summary = "Contrats d'un client par nom et prénom")
    @GetMapping("/client")
    public List<ContratDTO> findByClient(@RequestParam String nom,
                                         @RequestParam String prenom) {
        return contratService.findByClientNomPrenom(nom, prenom);
    }

    @Operation(summary = "Contrats arrivant à échéance sous N heures")
    @GetMapping("/echeance")
    public List<ContratDTO> findExpiringWithin(@RequestParam(defaultValue = "24") long heures) {
        if (heures < 0) throw new IllegalArgumentException("Le nombre d'heures doit être positif");
        LocalDate today = LocalDate.now();
        long jours = (heures + 23) / 24;
        return contratService.findExpiringBetween(today, today.plusDays(jours).plusDays(1));
    }

    @Operation(summary = "Chiffre d'affaires des contrats par agence")
    @GetMapping("/revenue/agences")
    public List<AgenceRevenueDTO> revenueByAgence() {
        return contratService.findRevenueByAgence();
    }
}