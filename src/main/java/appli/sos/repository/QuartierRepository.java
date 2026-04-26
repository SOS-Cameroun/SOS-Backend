package appli.sos.repository;

import appli.sos.model.Quartier;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.UUID;

@Repository
public interface QuartierRepository extends JpaRepository<Quartier, UUID> {
    java.util.List<Quartier> findByNomIn(java.util.List<String> noms);
    java.util.Optional<Quartier> findByNom(String nom);
}
