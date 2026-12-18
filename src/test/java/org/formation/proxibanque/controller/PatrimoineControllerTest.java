package org.formation.proxibanque.controller;

import org.formation.proxibanque.dto.PlacementCreateDto;
import org.formation.proxibanque.dto.PlacementDto;
import org.formation.proxibanque.exception.MetierException;
import org.formation.proxibanque.service.PatrimoineService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PatrimoineController.class)
class PatrimoineControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private PatrimoineService patrimoineService;

    @Test
    void placerDoitRetourner201() throws Exception {
        given(patrimoineService.placer(3L, new PlacementCreateDto(5L, "TOKYO", 100000)))
                .willReturn(new PlacementDto(1L, "TOKYO", 100000, LocalDate.of(2026, 12, 18)));

        mvc.perform(
                        post("/clients/3/placements")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {
                                            "compteId": 5,
                                            "bourse": "TOKYO",
                                            "montant": 100000
                                        }
                                        """)
                )
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.bourse").value("TOKYO"))
                .andExpect(jsonPath("$.montant").value(100000))
                .andExpect(jsonPath("$.date").value("2026-12-18"));
    }

    @Test
    void placerPourUnClientNonFortuneDoitRetourner400() throws Exception {
        given(patrimoineService.placer(1L, new PlacementCreateDto(1L, "PARIS", 500)))
                .willThrow(new MetierException("Le client n'est pas fortuné"));

        mvc.perform(
                        post("/clients/1/placements")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {
                                            "compteId": 1,
                                            "bourse": "PARIS",
                                            "montant": 500
                                        }
                                        """)
                )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erreur").value("Le client n'est pas fortuné"));
    }

    @Test
    void placerSurUneBourseInconnueDoitRetourner400() throws Exception {
        given(patrimoineService.placer(3L, new PlacementCreateDto(5L, "LONDRES", 100000)))
                .willThrow(new IllegalArgumentException("La bourse doit être PARIS, NEW_YORK ou TOKYO"));

        mvc.perform(
                        post("/clients/3/placements")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {
                                            "compteId": 5,
                                            "bourse": "LONDRES",
                                            "montant": 100000
                                        }
                                        """)
                )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erreur").value("La bourse doit être PARIS, NEW_YORK ou TOKYO"));
    }

    @Test
    void placerAvecCorpsInvalideDoitRetourner422() throws Exception {
        mvc.perform(
                        post("/clients/3/placements")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {
                                            "montant": -10
                                        }
                                        """)
                )
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.compteId").value("Le compte est obligatoire"))
                .andExpect(jsonPath("$.bourse").value("La bourse est obligatoire"))
                .andExpect(jsonPath("$.montant").value("Le montant doit être positif"));

        then(patrimoineService).shouldHaveNoInteractions();
    }
}
