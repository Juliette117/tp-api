package fr.ynov.catalogue.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
public class Produit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nomProduit;
    @Column(nullable = false, unique = true, length = 100)
    private String reference;
    // BigDecimal représente exactement les montants décimaux, contrairement à double.
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal prixUnitaire;
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal prixAchat;
    private int stock;
    @Column(nullable = false, length = 100)
    private String categorie;
    // Un type temporel permet les tris en base et une réponse JSON au format ISO 8601.
    @Column(nullable = false, updatable = false)
    private LocalDateTime dateCreation;
    private int statutCode; // 1 = en vente, 2 = epuise, 3 = retire du catalogue

    public Produit() {
    }

    public Produit(String nomProduit, String reference, BigDecimal prixUnitaire, BigDecimal prixAchat, int stock,
                   String categorie, LocalDateTime dateCreation, int statutCode) {
        this.nomProduit = nomProduit;
        this.reference = reference;
        this.prixUnitaire = prixUnitaire;
        this.prixAchat = prixAchat;
        this.stock = stock;
        this.categorie = categorie;
        this.dateCreation = dateCreation;
        this.statutCode = statutCode;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNomProduit() {
        return nomProduit;
    }

    public void setNomProduit(String nomProduit) {
        this.nomProduit = nomProduit;
    }

    public String getReference() {
        return reference;
    }

    public void setReference(String reference) {
        this.reference = reference;
    }

    public BigDecimal getPrixUnitaire() {
        return prixUnitaire;
    }

    public void setPrixUnitaire(BigDecimal prixUnitaire) {
        this.prixUnitaire = prixUnitaire;
    }

    public BigDecimal getPrixAchat() {
        return prixAchat;
    }

    public void setPrixAchat(BigDecimal prixAchat) {
        this.prixAchat = prixAchat;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public String getCategorie() {
        return categorie;
    }

    public void setCategorie(String categorie) {
        this.categorie = categorie;
    }

    public LocalDateTime getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(LocalDateTime dateCreation) {
        this.dateCreation = dateCreation;
    }

    public int getStatutCode() {
        return statutCode;
    }

    public void setStatutCode(int statutCode) {
        this.statutCode = statutCode;
    }
}
