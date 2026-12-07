package fr.ynov.catalogue.controller;

import fr.ynov.catalogue.exception.ProduitIntrouvableException;
import fr.ynov.catalogue.exception.StockInsuffisantException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

// Les erreurs métier utilisent les vrais statuts HTTP
@RestControllerAdvice
public class GestionnaireErreurs extends ResponseEntityExceptionHandler {

    @ExceptionHandler(ProduitIntrouvableException.class)
    public ProblemDetail produitIntrouvable(ProduitIntrouvableException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, exception.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail requeteInvalide(IllegalArgumentException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, exception.getMessage());
    }

    @ExceptionHandler(StockInsuffisantException.class)
    public ProblemDetail stockInsuffisant(StockInsuffisantException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, exception.getMessage());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail contrainteBase() {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT,
                "Les données ne respectent pas une contrainte du catalogue.");
    }
}
