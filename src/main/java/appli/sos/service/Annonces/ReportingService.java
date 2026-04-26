package appli.sos.service.Annonces;

import appli.sos.dto.Annonces.StatistiqueDTO;
import appli.sos.model.Alerte;
import appli.sos.model.Indice;
import appli.sos.repository.AlerteRepository;
import appli.sos.repository.AnnonceRepository;
import appli.sos.repository.IndiceRepository;
import lombok.RequiredArgsConstructor;
import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

/**
 * Service pour la generation de statistiques et de rapports PDF.
 * Implementation des UC80, UC81 en mode non-bloquant.
 */
@Service
@RequiredArgsConstructor
public class ReportingService {

    private final AlerteRepository alerteRepository;
    private final AnnonceRepository annonceRepository;
    private final IndiceRepository indiceRepository;

    /**
     * Recupere les statistiques globales du systeme.
     */
    public Mono<StatistiqueDTO> getStatistiques() {
        return Mono.fromCallable(() -> {
            List<Alerte> alertes = alerteRepository.findAll();
            List<Indice> indices = indiceRepository.findAll();

            Map<String, Long> alertesParType = alertes.stream()
                    .collect(Collectors.groupingBy(Alerte::getType, Collectors.counting()));

            Map<String, Long> indicesParStatut = indices.stream()
                    .collect(Collectors.groupingBy(i -> i.getStatut().name(), Collectors.counting()));

            return StatistiqueDTO.builder()
                    .totalAlertes(alertes.size())
                    .totalAnnonces(annonceRepository.count())
                    .totalIndices(indices.size())
                    .alertesParType(alertesParType)
                    .indicesParStatut(indicesParStatut)
                    .build();
        }).subscribeOn(Schedulers.boundedElastic());
    }

    /**
     * Genere un rapport PDF formel pour les alertes.
     */
    public Mono<byte[]> genererRapportAlertesPDF() {
        return Mono.fromCallable(() -> {
            List<Alerte> alertes = alerteRepository.findAll();
            
            // Chargement du template JRXML
            InputStream jxmlStream = getClass().getResourceAsStream("/reports/alertes_rapport.jrxml");
            JasperReport jasperReport = JasperCompileManager.compileReport(jxmlStream);
            
            // Conversion des alertes en une source de donnees Jasper
            JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(alertes);
            
            // Parametres du rapport
            Map<String, Object> parameters = new HashMap<>();
            parameters.put("TitreRapport", "Rapport Formel des Alertes SOS-Cameroun");
            parameters.put("TotalAlertes", (long) alertes.size());

            // Remplissage du rapport
            JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, parameters, dataSource);
            
            // Export en PDF
            return JasperExportManager.exportReportToPdf(jasperPrint);
        }).subscribeOn(Schedulers.boundedElastic());
    }
}
