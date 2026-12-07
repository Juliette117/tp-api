package fr.ynov.catalogue.exception;

public class StockInsuffisantException extends RuntimeException {
    public StockInsuffisantException() {
        super("Le stock disponible est insuffisant pour cette quantité.");
    }
}
