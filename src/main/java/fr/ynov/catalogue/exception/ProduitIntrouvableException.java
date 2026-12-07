package fr.ynov.catalogue.exception;

public class ProduitIntrouvableException extends RuntimeException {
    public ProduitIntrouvableException(Long id) {
        super("Le produit " + id + " est introuvable.");
    }
}
