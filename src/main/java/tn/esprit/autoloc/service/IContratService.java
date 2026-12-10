package tn.esprit.autoloc.service;

import java.util.List;
import java.time.LocalDate;
import tn.esprit.autoloc.dto.ContratRequestDTO;
import tn.esprit.autoloc.dto.ContratDTO;
import tn.esprit.autoloc.dto.AgenceRevenueDTO;

public interface IContratService {
    ContratDTO create(ContratRequestDTO dto);
    ContratDTO findById(Long id);
    List<ContratDTO> findAll();
    ContratDTO update(Long id, ContratRequestDTO dto);
    void deleteById(Long id);
    List<ContratDTO> findByClientNomPrenom(String nom, String prenom);
    List<ContratDTO> findExpiringBetween(LocalDate dateDebut, LocalDate dateFin);
    List<AgenceRevenueDTO> findRevenueByAgence();
}