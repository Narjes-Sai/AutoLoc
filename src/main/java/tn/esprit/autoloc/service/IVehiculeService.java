package tn.esprit.autoloc.service;

import java.time.LocalDate;
import java.util.List;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.dto.VehiculeRequestDTO;
import tn.esprit.autoloc.dto.VehiculeDTO;

public interface IVehiculeService {

    VehiculeDTO create(VehiculeRequestDTO dto);

    VehiculeDTO findById(Long id);

    List<VehiculeDTO> findAll();

    VehiculeDTO update(Long id, VehiculeRequestDTO dto);

    void deleteById(Long id);

    List<VehiculeDTO> findAvailable(String ville, CategorieVehicule categorie, LocalDate dateDebut, LocalDate dateFin);
}