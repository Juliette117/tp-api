package fr.ynov.catalogue.service;

import fr.ynov.catalogue.exception.ProduitIntrouvableException;
import fr.ynov.catalogue.exception.StockInsuffisantException;
import fr.ynov.catalogue.entity.Produit;
import fr.ynov.catalogue.repository.ProduitRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Locale;
import java.util.Map;

@Service
public class ProduitService {

    private final ProduitRepository repo;

    public ProduitService(ProduitRepository repo) {
        this.repo = repo;
    }

    public Page<Produit> tous(Pageable pagination) {
        return repo.findAll(pagination);
    }

    public Produit trouver(Long id) {
        verifierId(id);
        return repo.findById(id).orElseThrow(() -> new ProduitIntrouvableException(id));
    }

    public Produit creer(Produit produit) {
        // save() avec un id fourni pourrait écraser un produit existant.
        if (produit.getId() != null) {
            throw new IllegalArgumentException("L'identifiant est attribué par le serveur lors de la création.");
        }
        produit.setDateCreation(LocalDateTime.now());
        return repo.save(produit);
    }

    public Produit modifier(Produit produit) {
        // On charge une ligne existante au lieu de laisser save() créer un produit par erreur.
        Produit existant = findForUpdateById(produit.getId());
        existant.setNomProduit(produit.getNomProduit());
        existant.setReference(produit.getReference());
        existant.setPrixUnitaire(produit.getPrixUnitaire());
        existant.setPrixAchat(produit.getPrixAchat());
        existant.setStock(produit.getStock());
        existant.setCategorie(produit.getCategorie());
        existant.setStatutCode(produit.getStatutCode());
        // La date de création reste celle du produit initial. JPA enregistre les changements au commit.
        return existant;
    }

    public void supprimer(Long id) {
        repo.delete(findForUpdateById(id));
    }

    public Produit decrementerStock(Long id, int quantite) {
        if (quantite <= 0) {
            throw new IllegalArgumentException("La quantité à retirer doit être strictement positive.");
        }
        // Le verrou reste détenu jusqu'au commit : deux retraits ne peuvent pas lire le même ancien stock.
        Produit produit = findForUpdateById(id);
        if (produit.getStock() < quantite) {
            throw new StockInsuffisantException();
        }
        produit.setStock(produit.getStock() - quantite);
        if (produit.getStock() == 0 && produit.getStatutCode() == 1) {
            produit.setStatutCode(2);
        }
        return produit;
    }

    public Page<Produit> chercher(String categorie, String motCle, Pageable pagination) {
        // Les filtres sont exécutés en SQL, avant la pagination.
        Specification<Produit> filtre = (racine, requete, cb) -> cb.conjunction();
        if (categorie != null && !categorie.isBlank()) {
            filtre = filtre.and((racine, requete, cb) -> cb.equal(racine.get("categorie"), categorie));
        }
        if (motCle != null && !motCle.isBlank()) {
            // %, _ et le caractère d'échappement restent des caractères littéraux du mot recherché.
            String motif = "%" + motCle.toLowerCase(Locale.ROOT)
                    .replace("!", "!!").replace("%", "!%").replace("_", "!_") + "%";
            filtre = filtre.and((racine, requete, cb) ->
                    cb.like(cb.lower(racine.get("nomProduit")), motif, '!'));
        }
        return repo.findAll(filtre, pagination);
    }

    public Map<String, Object> statistiques() {
        // L'agrégation en base évite de charger tous les produits et ne révèle aucun coût d'achat.
        return Map.of("nombreProduits", repo.count(), "valeurStockAuPrixVente", repo.calculateTotalStockValueAtSellingPrice());
    }

    private Produit findForUpdateById(Long id) {
        verifierId(id);
        return repo.findForUpdateById(id).orElseThrow(() -> new ProduitIntrouvableException(id));
    }

    private void verifierId(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Un identifiant strictement positif est obligatoire.");
        }
    }
}
