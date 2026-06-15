package fr.techstore;

import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.filter.Filter;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Produces;

import static dev.langchain4j.store.embedding.filter.MetadataFilterBuilder.metadataKey;

@ApplicationScoped
public class ConfigurationRAG {

    @Produces
    public ContentRetriever contentRetriever(
            EmbeddingStore<TextSegment> store, 
            EmbeddingModel model) {
        
        // 1. On crée le filtre strict basé sur la métadonnée insérée lors de l'ingestion
        Filter filtreAvantVente = metadataKey("departement").isEqualTo("avant_vente");

        // 2. On fabrique le moteur de recherche (Retriever) avec ces œillères
        return EmbeddingStoreContentRetriever.builder()
                .embeddingStore(store)
                .embeddingModel(model)
                .maxResults(3) 
                .filter(filtreAvantVente) 
                .build();
    }
     
}