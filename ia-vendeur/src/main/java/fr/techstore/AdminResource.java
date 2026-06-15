package fr.techstore;

import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

@Path("/api/admin")
public class AdminResource {

    @Inject
    IngestionService ingestionService;

    // Quand tu iras sur cette URL, ça lancera le téléchargement vers Supabase
    @GET
    @Path("/ingest")
    @Produces(MediaType.TEXT_PLAIN)
    public String declencherIngestion() {
        return ingestionService.ingererCatalogue();
    }
}