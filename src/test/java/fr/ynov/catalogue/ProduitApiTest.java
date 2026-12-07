package fr.ynov.catalogue;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import fr.ynov.catalogue.exception.StockInsuffisantException;
import fr.ynov.catalogue.entity.Produit;
import fr.ynov.catalogue.repository.ProduitRepository;
import fr.ynov.catalogue.service.ProduitService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Tests avec le vrai contrôleur, le vrai service et H2 : ils vérifient aussi les transactions et le SQL.
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:catalogue-test")
@AutoConfigureMockMvc
class ProduitApiTest {

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;
    @Autowired ProduitRepository repository;
    @Autowired ProduitService service;

    private Produit produit;

    @BeforeEach
    void preparerCatalogue() {
        repository.deleteAll();
        produit = repository.save(new Produit("Clavier", "CLAVIER-TEST", new BigDecimal("49.90"),
                new BigDecimal("21.50"), 5, "peripheriques", LocalDateTime.of(2026, 9, 1, 9, 0), 1));
    }

    @Test
    void creerAttribueUnIdEtNeDivulguePasLePrixAchat() throws Exception {
        mvc.perform(post("/api/produits/create").contentType(MediaType.APPLICATION_JSON)
                        .content(requeteValide().toString()))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", org.hamcrest.Matchers.startsWith("/api/produits/getById?id=")))
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.dateCreation").isString())
                .andExpect(jsonPath("$.prixAchat").doesNotExist())
                .andExpect(jsonPath("$.prix_unitaire").value(12.30));
        assertThat(repository.count()).isEqualTo(2);
    }

    @Test
    void creerAvecUnIdNePeutPasEcraserUnProduit() throws Exception {
        ObjectNode requete = requeteValide().put("id", produit.getId());
        mvc.perform(post("/api/produits/create").contentType(MediaType.APPLICATION_JSON).content(requete.toString()))
                .andExpect(status().isBadRequest());
        assertThat(repository.findById(produit.getId()).orElseThrow().getNomProduit()).isEqualTo("Clavier");
    }

    @ParameterizedTest
    @ValueSource(strings = {"nomProduit", "reference", "prix_unitaire", "prixAchat", "stock", "categorie", "statutCode"})
    void unChampObligatoireAbsentEstRefuse(String champ) throws Exception {
        ObjectNode requete = requeteValide();
        requete.remove(champ);
        mvc.perform(post("/api/produits/create").contentType(MediaType.APPLICATION_JSON).content(requete.toString()))
                .andExpect(status().isBadRequest());
        assertThat(repository.count()).isEqualTo(1);
    }

    @ParameterizedTest
    @CsvSource({"nomProduit, ' '", "prix_unitaire, -1", "prixAchat, 1.234", "stock, -1", "statutCode, 4"})
    void uneValeurInvalideEstRefusee(String champ, String valeur) throws Exception {
        ObjectNode requete = requeteValide();
        requete.put(champ, valeur);
        mvc.perform(post("/api/produits/create").contentType(MediaType.APPLICATION_JSON).content(requete.toString()))
                .andExpect(status().isBadRequest());
    }

    @Test
    void lesProduitsAbsentsRendent404() throws Exception {
        mvc.perform(get("/api/produits/getById").param("id", "999999")).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404)).andExpect(jsonPath("$.trace").doesNotExist());
        mvc.perform(delete("/api/produits/delete").param("id", "999999")).andExpect(status().isNotFound());
        mvc.perform(post("/api/produits/decrementer-stock").param("id", "999999").param("qte", "1"))
                .andExpect(status().isNotFound());
    }

    @Test
    void lesMethodesDangereusesSontRefusees() throws Exception {
        mvc.perform(get("/api/produits/delete").param("id", produit.getId().toString()))
                .andExpect(status().isMethodNotAllowed());
        mvc.perform(get("/api/produits/decrementer-stock").param("id", produit.getId().toString()).param("qte", "1"))
                .andExpect(status().isMethodNotAllowed());
        mvc.perform(post("/api/produits/update").contentType(MediaType.APPLICATION_JSON).content(requeteValide().toString()))
                .andExpect(status().isMethodNotAllowed());
        assertThat(repository.findById(produit.getId()).orElseThrow().getStock()).isEqualTo(5);
    }

    @Test
    void modifierExigeUnProduitExistantEtPreserveLaDateCreation() throws Exception {
        mvc.perform(put("/api/produits/update").contentType(MediaType.APPLICATION_JSON).content(requeteValide().toString()))
                .andExpect(status().isBadRequest());
        mvc.perform(put("/api/produits/update").contentType(MediaType.APPLICATION_JSON)
                        .content(requeteValide().put("id", 999999).toString()))
                .andExpect(status().isNotFound());
        mvc.perform(put("/api/produits/update").contentType(MediaType.APPLICATION_JSON)
                        .content(requeteValide().put("id", produit.getId()).toString()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.nomProduit").value("Souris"));
        assertThat(repository.count()).isEqualTo(1);
        assertThat(repository.findById(produit.getId()).orElseThrow().getDateCreation()).isEqualTo(produit.getDateCreation());
    }

    @ParameterizedTest
    @CsvSource({"-10, 400", "0, 400", "6, 409"})
    void unRetraitInvalideNeChangePasLeStock(int quantite, int statut) throws Exception {
        mvc.perform(post("/api/produits/decrementer-stock").param("id", produit.getId().toString())
                        .param("qte", Integer.toString(quantite)))
                .andExpect(status().is(statut));
        assertThat(repository.findById(produit.getId()).orElseThrow().getStock()).isEqualTo(5);
    }

    @Test
    void retirerToutLeStockMarqueLeProduitEpuise() throws Exception {
        mvc.perform(post("/api/produits/decrementer-stock").param("id", produit.getId().toString()).param("qte", "5"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.stock_restant").value(0));
        assertThat(repository.findById(produit.getId()).orElseThrow().getStatutCode()).isEqualTo(2);
    }

    @Test
    void deuxRetraitsConcurrentsNePeuventPasDepasserLeStock() throws Exception {
        var executor = Executors.newFixedThreadPool(2);
        var depart = new CountDownLatch(1);
        Callable<Integer> retrait = () -> {
            if (!depart.await(5, TimeUnit.SECONDS)) {
                throw new IllegalStateException("Le départ des retraits a expiré.");
            }
            try {
                service.decrementerStock(produit.getId(), 4);
                return 200;
            } catch (StockInsuffisantException exception) {
                return 409;
            }
        };
        try {
            var premier = executor.submit(retrait);
            var second = executor.submit(retrait);
            depart.countDown();
            List<Integer> statuts = new ArrayList<>();
            statuts.add(premier.get(10, TimeUnit.SECONDS));
            statuts.add(second.get(10, TimeUnit.SECONDS));
            assertThat(statuts).containsExactlyInAnyOrder(200, 409);
            assertThat(repository.findById(produit.getId()).orElseThrow().getStock()).isEqualTo(1);
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    void lesListesSontPagineesEtLesStatistiquesNeDivulguentPasLaConfiguration() throws Exception {
        mvc.perform(get("/api/produits/getAll").param("taille", "1"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].prixAchat").doesNotExist());
        mvc.perform(get("/api/produits/getAll").param("taille", "101")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/produits/getAll").param("page", "-1")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/produits/tout")).andExpect(status().isOk())
                .andExpect(jsonPath("$.configuration").doesNotExist())
                .andExpect(jsonPath("$.statistiques.valeurStockAuPrixAchat").doesNotExist())
                .andExpect(jsonPath("$.statistiques.valeurStockAuPrixVente").value(249.50));
    }

    @Test
    void laRechercheFiltreEnBaseEtEchappeLesJokersSql() throws Exception {
        mvc.perform(post("/api/produits/search").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"categorie\":\"peripheriques\",\"motCle\":\"CLAV\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.page.totalElements").value(1));
        mvc.perform(post("/api/produits/search").contentType(MediaType.APPLICATION_JSON).content("{\"motCle\":\"%\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.page.totalElements").value(0));
    }

    @Test
    void uneReferenceDupliqueeEstRefuseeSansDivulguerLeSql() throws Exception {
        mvc.perform(post("/api/produits/create").contentType(MediaType.APPLICATION_JSON)
                        .content(requeteValide().put("reference", produit.getReference()).toString()))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.trace").doesNotExist());
        assertThat(repository.count()).isEqualTo(1);
    }

    @Test
    void supprimerRetourne204EtRetireLeProduit() throws Exception {
        mvc.perform(delete("/api/produits/delete").param("id", produit.getId().toString()))
                .andExpect(status().isNoContent());
        assertThat(repository.existsById(produit.getId())).isFalse();
    }

    private ObjectNode requeteValide() {
        return mapper.createObjectNode().put("nomProduit", "Souris").put("reference", "SOURIS-TEST")
                .put("prix_unitaire", new BigDecimal("12.30")).put("prixAchat", new BigDecimal("6.10"))
                .put("stock", 10).put("categorie", "peripheriques").put("statutCode", 1);
    }
}
