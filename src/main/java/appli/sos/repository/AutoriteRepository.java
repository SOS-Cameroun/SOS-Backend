package appli.sos.repository;

import appli.sos.model.Autorite;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.UUID;

/**
 * Repertoire pour l'entite Autorite.
 */
@Repository
public interface AutoriteRepository extends JpaRepository<Autorite, UUID> {
}
