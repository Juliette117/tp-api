package fr.ynov.catalogue.controller;

import fr.ynov.catalogue.dto.ProduitReponse;
import fr.ynov.catalogue.dto.ProduitRequete;
import fr.ynov.catalogue.entity.Produit;
import fr.ynov.catalogue.service.ProduitService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.Map;

@RestController
@RequestMapping("/api/produits")
public class ProduitController {

    private final ProduitService service;

    // L'injection par constructeur rend la dépendance explicite
    // Le contrôleur ne manipule plus directement le repository
    public ProduitController(ProduitService service) {
        this.service = service;
    }

    @GetMapping("/getAll")
    public Page<ProduitReponse> getAllProduits(@RequestParam(defaultValue = "0") int page,
                                              @RequestParam(defaultValue = "20") int taille) {
        // Une page limitée évite de charger et de renvoyer tout le catalogue.
        return service.tous(pagination(page, taille)).map(ProduitReponse::depuis);
    }

    @GetMapping("/getById")
    public ProduitReponse getProduitById(@RequestParam Long id) {
        // Une absence remonte au gestionnaire d'erreurs : HTTP 404, jamais un faux succès 200.
        return ProduitReponse.depuis(service.trouver(id));
    }

    @PostMapping("/create")
    public ResponseEntity<ProduitReponse> createProduit(@Valid @RequestBody ProduitRequete requete) {
        // Les DTO empêchent le client de modifier les champs gérés par le serveur.
        Produit produit = service.creer(requete.versProduit());
        return ResponseEntity.created(URI.create("/api/produits/getById?id=" + produit.getId()))
                .body(ProduitReponse.depuis(produit));
    }

    // PUT remplace les données modifiables du produit ; tous les champs sont donc obligatoires.
    @PutMapping("/update")
    public ProduitReponse updateProduit(@Valid @RequestBody ProduitRequete requete) {
        return ProduitReponse.depuis(service.modifier(requete.versProduit()));
    }

    // Une lecture GET ne doit jamais supprimer des données.
    @DeleteMapping("/delete")
    public ResponseEntity<Void> deleteProduit(@RequestParam Long id) {
        service.supprimer(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/search")
    public Page<ProduitReponse> searchProduits(@Valid @RequestBody CriteresRecherche criteres,
                                              @RequestParam(defaultValue = "0") int page,
                                              @RequestParam(defaultValue = "20") int taille) {
        return service.chercher(criteres.categorie(), criteres.motCle(), pagination(page, taille))
                .map(ProduitReponse::depuis);
    }

    // POST signale une modification ; GET sur cette URL renvoie désormais HTTP 405.
    @PostMapping("/decrementer-stock")
    public Map<String, Object> decrementerStock(@RequestParam Long id, @RequestParam int qte) {
        // La validation du stock et le verrouillage sont centralisés dans le service.
        Produit produit = service.decrementerStock(id, qte);
        return Map.of("status", "ok", "stock_restant", produit.getStock());
    }
    // tout ?
    @GetMapping("/tout")
    public Map<String, Object> tout(@RequestParam(defaultValue = "0") int page,
                                    @RequestParam(defaultValue = "20") int taille) {
        // Aucune URL de base, aucun utilisateur ni prix n'est exposé.
        return Map.of("produits", service.tous(pagination(page, taille)).map(ProduitReponse::depuis),
                "statistiques", service.statistiques());
    }

    private Pageable pagination(int page, int taille) {
        if (page < 0 || taille < 1 || taille > 100) {
            throw new IllegalArgumentException("La page doit être positive ou nulle et la taille comprise entre 1 et 100.");
        }
        // Un tri stable évite qu'un produit change de page sans modification des données.
        return PageRequest.of(page, taille, Sort.by("id"));
    }

    public record CriteresRecherche(@Size(max = 100) String categorie,
                                   @Size(max = 255) String motCle) {
    }
}
