package fr.techstore;

import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.jboss.resteasy.reactive.RestQuery;

@Path("/api/vendeur")
public class VendeurResource {

    @Inject
    VendeurIA vendeurIA;

    @GET
    @Produces(MediaType.TEXT_PLAIN)
    public String discuterAvecLeVendeur(
            @RestQuery String clientId, 
            @RestQuery String message) {
            
        if (clientId == null || clientId.isBlank()) {
            clientId = "client-anonyme";
        }
        
        return vendeurIA.discuter(clientId, message);
    }
}