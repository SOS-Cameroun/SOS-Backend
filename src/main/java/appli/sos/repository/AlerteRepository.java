package appli.sos.repository;

import appli.sos.model.Alerte;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.UUID;
import java.util.*;
/**
 * Repertoire pour l'entite Alerte.
 */
@Repository
public interface AlerteRepository extends JpaRepository<Alerte, UUID> {
    
    @org.springframework.data.jpa.repository.EntityGraph(attributePaths = {"medias"})
    List<Alerte> findAll();
}
