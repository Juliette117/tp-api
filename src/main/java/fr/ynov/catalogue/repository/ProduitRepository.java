package fr.ynov.catalogue.repository;

import fr.ynov.catalogue.entity.Produit;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.util.Optional;

public interface ProduitRepository extends JpaRepository<Produit, Long>, JpaSpecificationExecutor<Produit> {
    
    // Spring Data déduit la recherche de ById ; @Lock protège les écritures concurrentes.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Produit> findForUpdateById(Long id);

    // Une somme ne peut pas être déduite du nom de la méthode : @Query est nécessaire.
    // Le total est calculé en base, sans charger tous les produits en mémoire.
    @Query("select coalesce(sum(p.prixUnitaire * p.stock), 0) from Produit p")
    BigDecimal calculateTotalStockValueAtSellingPrice();
}
