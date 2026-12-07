package fr.ynov.catalogue.dto;

import fr.ynov.catalogue.entity.Produit;

import java.math.BigDecimal;
import java.time.LocalDateTime;


// DTO renvoyé au client

public record ProduitReponse(Long id, String nomProduit, String reference, BigDecimal prix_unitaire,
                             int stock, String categorie, LocalDateTime dateCreation, int statutCode) {

    // Mapper
    // Convertit l'entité persistée en réponse publique en sélectionnant les champs à exposer.
    public static ProduitReponse depuis(Produit produit) {
        return new ProduitReponse(
                produit.getId(),
                produit.getNomProduit(),
                produit.getReference(),
                produit.getPrixUnitaire(),
                produit.getStock(),
                produit.getCategorie(),
                produit.getDateCreation(),
                produit.getStatutCode());
    }
}
