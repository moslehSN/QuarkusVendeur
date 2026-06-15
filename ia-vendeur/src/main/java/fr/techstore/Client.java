package fr.techstore;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.*;

@Entity
@Table(name = "client")
public class Client extends PanacheEntityBase {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(unique = true)
    public String email;
    
    public String nom;

    // Fonction pratique pour chercher un client par son email
    public static Client findByEmail(String email) {
        return find("email", email).firstResult();
    }
}