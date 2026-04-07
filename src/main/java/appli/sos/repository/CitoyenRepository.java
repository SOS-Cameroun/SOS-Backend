package appli.sos.repository;

import appli.sos.model.Citoyen;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.UUID;

@Repository
public interface CitoyenRepository extends JpaRepository<Citoyen, UUID> {
}
