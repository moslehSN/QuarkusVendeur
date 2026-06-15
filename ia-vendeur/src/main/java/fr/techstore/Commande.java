package fr.techstore;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;

@Entity
@Table(name = "commande")
public class Commande extends PanacheEntityBase {
    
    @Id
    public String numero;
    
    @Column(name = "nom_produit")
    public String nomProduit;
    
    public String statut;
    
    @Column(name = "date_commande")
    public LocalDate dateCommande;
    
    @Column(name = "date_livraison")
    public LocalDate dateLivraison; 
    
    @Column(name = "email_client")
    public String emailClient;
    
    @Column(name = "facture_editee")
    public boolean factureEditee;
}