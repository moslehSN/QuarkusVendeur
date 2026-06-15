package fr.techstore;

import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.time.LocalDate;
import java.util.Random;
import java.util.UUID;

@Path("/api/achat")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class AchatResource {

    public record DemandeAchat(String email, String nom, java.util.List<String> produits) {}

    @POST
    @Transactional
    public Response validerAchat(DemandeAchat demande) {
        // 1. Gestion Client
        Client client = Client.findByEmail(demande.email());
        if (client == null) {
            client = new Client();
            client.email = demande.email();
            client.nom = demande.nom();
            client.persist();
        }

        // 2. Création de la commande avec les champs du collègue
        Commande commande = new Commande();
        commande.numero = "CMD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        
        // On respecte les noms de variables : nomProduit, dateCommande, etc.
        commande.nomProduit = String.join(", ", demande.produits());
        commande.emailClient = client.email;
        commande.dateCommande = LocalDate.now();
        commande.dateLivraison = LocalDate.now().plusDays(5);
        commande.factureEditee = true;

        // Statut aléatoire
        String[] pool = {"EXPEDIEE", "EN_PREPARATION", "ANNULEE", "RETOUR_EN_COURS"};
        commande.statut = pool[new Random().nextInt(pool.length)];

        commande.persist();
        return Response.ok(commande).build();
    }
}