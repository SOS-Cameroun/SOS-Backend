package appli.sos.repository;

import appli.sos.model.Indice;
import appli.sos.model.IndiceStatut;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

/**
 * Repertoire pour l'entite Indice.
 * Permet la gestion des indices partages par les citoyens.
 */
@Repository
public interface IndiceRepository extends JpaRepository<Indice, UUID> {
    
    /**
     * Liste les indices par statut avec chargement immédiat des médias.
     */
    @org.springframework.data.jpa.repository.EntityGraph(attributePaths = {"medias"})
    List<Indice> findByStatut(IndiceStatut statut);
    
    /**
     * Liste les indices notifies pour une alerte particuliere.
     */
    /**
     * Liste les indices liés à une annonce particulière.
     */
    @org.springframework.data.jpa.repository.EntityGraph(attributePaths = {"medias"})
    List<Indice> findByAnnonceId(UUID annonceId);

    @org.springframework.data.jpa.repository.EntityGraph(attributePaths = {"medias"})
    List<Indice> findAll();
}
