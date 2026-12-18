package org.formation.proxibanque.controller;

import org.formation.proxibanque.exception.MetierException;
import org.formation.proxibanque.service.VirementService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.BDDMockito.then;
import static org.mockito.BDDMockito.willThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(VirementController.class)
class VirementControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private VirementService virementService;

    private final String virement = """
            {
                "sourceId": 1,
                "destinationId": 2,
                "montant": 100
            }
            """;

    @Test
    void virementDoitRetourner200() throws Exception {
        mvc.perform(post("/virements").contentType(MediaType.APPLICATION_JSON).content(virement))
                .andExpect(status().isOk());

        then(virementService).should().virement(1L, 2L, 100);
    }

    @Test
    void virementAvecSoldeInsuffisantDoitRetourner400() throws Exception {
        willThrow(new MetierException("Solde insuffisant sur le compte CE0001"))
                .given(virementService).virement(1L, 2L, 100);

        mvc.perform(post("/virements").contentType(MediaType.APPLICATION_JSON).content(virement))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erreur").value("Solde insuffisant sur le compte CE0001"));
    }

    @Test
    void virementVersUnCompteIntrouvableDoitRetourner400() throws Exception {
        willThrow(new MetierException("Compte introuvable : 2"))
                .given(virementService).virement(1L, 2L, 100);

        mvc.perform(post("/virements").contentType(MediaType.APPLICATION_JSON).content(virement))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erreur").value("Compte introuvable : 2"));
    }

    @Test
    void virementSansCompteSourceDoitRetourner422() throws Exception {
        mvc.perform(
                        post("/virements")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {
                                            "destinationId": 2,
                                            "montant": 100
                                        }
                                        """)
                )
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.sourceId").value("Le compte source est obligatoire"));

        then(virementService).shouldHaveNoInteractions();
    }
}
