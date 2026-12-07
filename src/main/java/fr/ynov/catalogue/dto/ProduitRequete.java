package fr.ynov.catalogue.dto;

import fr.ynov.catalogue.entity.Produit;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;


// DTO reçu dans le corps JSON d'une demande de création ou de modification
public record ProduitRequete(
        Long id,
        String nomProduit,
        String reference,
        BigDecimal prix_unitaire,
        BigDecimal prixAchat,
        Integer stock,
        String categorie,
        Integer statutCode) {

    // Mapper
    // Construit l'entité qui sera traitée par le service ; cette conversion ne l'enregistre pas en base.
    public Produit versProduit() {
        // La date reste null ici : le service la renseigne en création ou conserve la date existante.
        Produit produit = new Produit(nomProduit, reference, prix_unitaire, prixAchat,
                stock, categorie, null, statutCode);
        produit.setId(id);
        return produit;
    }
}
