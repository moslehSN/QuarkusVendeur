package fr.techstore;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.Metadata;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.EmbeddingStoreIngestor;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.jboss.logging.Logger;

import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class IngestionService {

    private static final Logger LOG = Logger.getLogger(IngestionService.class);

    @Inject
    EmbeddingModel embeddingModel;

    @Inject
    EmbeddingStore<dev.langchain4j.data.segment.TextSegment> embeddingStore;

    
    // --- 1. LES NOUVELLES STRUCTURES (MOULES JAVA) ---

    public record FacturationJSON(
            double prix_unitaire_ht, 
            double taux_tva_pourcentage, 
            double eco_participation_ttc) {}

    public record AvantVenteJSON(
            String pitch, 
            List<String> specs, 
            List<String> arguments_cles,
            List<String> accessoires_recommandes,
            int prix, 
            int stock, 
            String cible) {}

    public record SavJSON(
            String garantie_legale,
            String delai_retractation,
            List<String> pannes_frequentes,
            String action_sav_recommandee,
            String pieces_detachees_disponibilite,
            String indice_reparabilite,
            String modalites_retour,
            String appareil_de_pret,
            String delai_reparation_moyen,
            String exclusions_garantie,
            String forfait_reparation_hors_garantie,
            String niveau_intervention_requis,
            String outil_diagnostic_recommande,
            String niveau_fiabilite) {}

    // Les sous-structures du Support
    public record ResolutionPanneJSON(
            String type_panne, 
            String action_immediate) {}

    public record SupportJSON(
            List<String> codes_erreur_frequents,
            String outil_diagnostic,
            String procedure_secours,
            List<ResolutionPanneJSON> resolution_pannes) {}

    // Le moule principal
    public record ProduitJSON(
            String nom_produit, 
            String reference_sku, 
            String categorie, 
            FacturationJSON facturation, 
            AvantVenteJSON avant_vente, 
            SavJSON sav, 
            SupportJSON support) {} // Remplacé par l'objet SupportJSON

    // --- 2. LE MOTEUR D'INGESTION ---

    public String ingererCatalogue() {
        LOG.info("🔄 Début du traitement JSON INTÉGRAL...");

        try {
            ObjectMapper mapper = new ObjectMapper();
            List<ProduitJSON> produits = mapper.readValue(
                    Paths.get("src/main/resources/rag/catalogue.json").toFile(), 
                    new TypeReference<List<ProduitJSON>>(){}
            );

            List<Document> documentsAInserer = new ArrayList<>();

            for (ProduitJSON p : produits) {
                
                // === CASE 1 : AVANT-VENTE (Avec Facturation intégrée) ===
                if (p.avant_vente() != null) {
                    String texteVente = String.format(
                        "DESCRIPTION : %s SPECS : %s. ARGUMENTS DE VENTE : %s. CROSS-SELLING (Accessoires) : %s. PRIX TTC : %d euros. STOCK : %d unités. CIBLE : %s. DETAILS FACTURATION : Prix unitaire HT %.2f euros, TVA %.1f%%, Eco-participation %.2f euros.",
                        p.avant_vente().pitch(),
                        String.join(", ", p.avant_vente().specs()),
                        String.join(", ", p.avant_vente().arguments_cles()),
                        String.join(", ", p.avant_vente().accessoires_recommandes()),
                        p.avant_vente().prix(),
                        p.avant_vente().stock(),
                        p.avant_vente().cible(),
                        p.facturation().prix_unitaire_ht(),
                        p.facturation().taux_tva_pourcentage(),
                        p.facturation().eco_participation_ttc()
                    );

                    Metadata metaVente = new Metadata()
                            .put("produit", p.nom_produit())
                            .put("sku", p.reference_sku())
                            .put("categorie", p.categorie())
                            .put("departement", "avant_vente");
                            
                    documentsAInserer.add(Document.from(texteVente, metaVente));
                }

                // === CASE 2 : SAV (Totalité des 14 champs) ===
                if (p.sav() != null) {
                    String texteSav = String.format(
                        "GARANTIE LÉGALE : %s. DÉLAI RÉTRACTATION : %s. PANNES FRÉQUENTES : %s. ACTION SAV RECOMMANDÉE : %s. PIÈCES DÉTACHÉES : %s. INDICE RÉPARABILITÉ : %s. MODALITÉS RETOUR : %s. APPAREIL DE PRÊT : %s. DÉLAI RÉPARATION MOYEN : %s. EXCLUSIONS GARANTIE : %s. FORFAIT HORS GARANTIE : %s. NIVEAU INTERVENTION REQUIS : %s. OUTIL DIAGNOSTIC : %s. FIABILITÉ : %s.",
                        p.sav().garantie_legale(),
                        p.sav().delai_retractation(),
                        String.join(", ", p.sav().pannes_frequentes()),
                        p.sav().action_sav_recommandee(),
                        p.sav().pieces_detachees_disponibilite(),
                        p.sav().indice_reparabilite(),
                        p.sav().modalites_retour(),
                        p.sav().appareil_de_pret(),
                        p.sav().delai_reparation_moyen(),
                        p.sav().exclusions_garantie(),
                        p.sav().forfait_reparation_hors_garantie(),
                        p.sav().niveau_intervention_requis(),
                        p.sav().outil_diagnostic_recommande(),
                        p.sav().niveau_fiabilite()
                    );

                    Metadata metaSav = new Metadata()
                            .put("produit", p.nom_produit())
                            .put("sku", p.reference_sku())
                            .put("departement", "sav");
                            
                    documentsAInserer.add(Document.from(texteSav, metaSav));
                }

                // === CASE 3 : SUPPORT (Avec formatage des sous-listes) ===
                if (p.support() != null) {
                    // On construit un texte lisible pour le tableau des résolutions de pannes
                    StringBuilder listeResolutions = new StringBuilder();
                    if (p.support().resolution_pannes() != null) {
                        for (ResolutionPanneJSON res : p.support().resolution_pannes()) {
                            listeResolutions.append("[").append(res.type_panne()).append(" -> Action : ").append(res.action_immediate()).append("] ");
                        }
                    }

                    String texteSupport = String.format(
                        "CODES ERREUR FRÉQUENTS : %s. OUTIL DIAGNOSTIC : %s. PROCÉDURE DE SECOURS : %s. RÉSOLUTION DES PANNES : %s",
                        p.support().codes_erreur_frequents() != null ? String.join(", ", p.support().codes_erreur_frequents()) : "Aucun",
                        p.support().outil_diagnostic(),
                        p.support().procedure_secours(),
                        listeResolutions.toString()
                    );

                    Metadata metaSupport = new Metadata()
                            .put("produit", p.nom_produit())
                            .put("sku", p.reference_sku())
                            .put("departement", "support");
                            
                    documentsAInserer.add(Document.from(texteSupport, metaSupport));
                }
            }

            EmbeddingStoreIngestor ingestor = EmbeddingStoreIngestor.builder()
                    .embeddingModel(embeddingModel)
                    .embeddingStore(embeddingStore)
                    .build();

            ingestor.ingest(documentsAInserer);
            
            LOG.info("✅ Succès : " + produits.size() + " produits insérés avec l'intégralité de leurs données !");
            return "Ingestion JSON intégrale parfaite !";
            
        } catch (Exception e) {
            LOG.error("❌ Erreur : " + e.getMessage());
            e.printStackTrace(); 
            return "Erreur d'ingestion JSON.";
        }
    }
}