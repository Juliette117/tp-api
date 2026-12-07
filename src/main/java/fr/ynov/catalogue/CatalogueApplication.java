package fr.ynov.catalogue;

import fr.ynov.catalogue.entity.Produit;
import fr.ynov.catalogue.repository.ProduitRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.data.web.config.EnableSpringDataWebSupport;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@SpringBootApplication
// Spring Data fournit un format JSON stable pour les pages, indépendant de PageImpl.
@EnableSpringDataWebSupport(pageSerializationMode = EnableSpringDataWebSupport.PageSerializationMode.VIA_DTO)
public class CatalogueApplication {

    public static void main(String[] args) {
        SpringApplication.run(CatalogueApplication.class, args);
    }

    /** Quelques produits au demarrage. */
    @Bean
    CommandLineRunner donneesDeDepart(ProduitRepository repository) {
        return args -> {
            // Les chaînes décimales évitent d'introduire les approximations d'un double.
            repository.save(new Produit("Clavier mecanique", "CLAVIER-01", new BigDecimal("49.90"), new BigDecimal("21.50"), 50, "peripheriques", LocalDateTime.of(2026, 9, 1, 9, 0), 1));
            repository.save(new Produit("Souris sans fil", "SOURIS-02", new BigDecimal("19.90"), new BigDecimal("7.80"), 200, "peripheriques", LocalDateTime.of(2026, 9, 1, 9, 5), 1));
            repository.save(new Produit("Ecran 27 pouces", "ECRAN-03", new BigDecimal("189.00"), new BigDecimal("120.00"), 12, "ecrans", LocalDateTime.of(2026, 9, 2, 14, 30), 1));
            repository.save(new Produit("Ecran 34 pouces incurve", "ECRAN-04", new BigDecimal("399.00"), new BigDecimal("260.00"), 4, "ecrans", LocalDateTime.of(2026, 9, 2, 14, 45), 1));
            repository.save(new Produit("Casque audio", "CASQUE-05", new BigDecimal("59.00"), new BigDecimal("24.00"), 30, "audio", LocalDateTime.of(2026, 9, 3, 11, 10), 3));
        };
    }
}
