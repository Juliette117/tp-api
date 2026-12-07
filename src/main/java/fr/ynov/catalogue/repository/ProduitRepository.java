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

    Optional<Produit> findForUpdateById(Long id);

    // Le total est calculé en base, sans charger tous les produits en mémoire.
    BigDecimal calculateTotalStockValueAtSellingPrice();
}
