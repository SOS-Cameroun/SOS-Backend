package appli.sos.repository;

import appli.sos.model.Annonce;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

/**
 * Repertoire pour l'entite Annonce.
 * Permet la gestion des annonces de l'etat.
 */
@Repository
public interface AnnonceRepository extends JpaRepository<Annonce, UUID> {

    @org.springframework.data.jpa.repository.EntityGraph(attributePaths = {"medias"})
    List<Annonce> findAll();

    @org.springframework.data.jpa.repository.EntityGraph(attributePaths = {"medias"})
    List<Annonce> findByPublieeTrue();

    /**
     * Recherche les citoyens situes dans une zone specifique.
     * Cette requete utilise PostGIS pour le ciblage geographique.
     */
    @Query(value = "SELECT c.id FROM citoyen c WHERE ST_Within(c.localisation, :zone) = true", nativeQuery = true)
    List<UUID> findCitizenIdsInZone(@Param("zone") Object zone);
}
