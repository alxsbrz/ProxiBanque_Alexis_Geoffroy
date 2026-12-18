package org.formation.proxibanque.controller;

import org.formation.proxibanque.dto.ClientCreateDto;
import org.formation.proxibanque.dto.ClientDto;
import org.formation.proxibanque.dto.ClientUpdateDto;
import org.formation.proxibanque.exception.MetierException;
import org.formation.proxibanque.service.ClientService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ClientController.class)
class ClientControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private ClientService clientService;

    private final ClientDto dupont = new ClientDto(
            1L, "Dupont", "Jean", "12 rue des Lilas", "75011", "Paris", "0601020304", "PARTICULIER");

    private final String nouveauClient = """
            {
                "conseillerId": 1,
                "nom": "Dupont",
                "prenom": "Jean",
                "adresse": "12 rue des Lilas",
                "codePostal": "75011",
                "ville": "Paris",
                "telephone": "0601020304",
                "type": "PARTICULIER"
            }
            """;

    @Test
    void creerClientDoitRetourner201() throws Exception {
        given(clientService.creerClient(any(ClientCreateDto.class))).willReturn(dupont);

        mvc.perform(post("/clients").contentType(MediaType.APPLICATION_JSON).content(nouveauClient))
                .andDo(print())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nom").value("Dupont"));
    }

    @Test
    void creerClientAvecCorpsInvalideDoitRetourner422() throws Exception {
        mvc.perform(
                        post("/clients")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        """
                                                {
                                                    "prenom": "Jean"
                                                }
                                                """
                                )
                )
                .andDo(print())
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.conseillerId").value("Le conseiller est obligatoire"))
                .andExpect(jsonPath("$.nom").value("Le nom est obligatoire"))
                .andExpect(jsonPath("$.type").value("Le type est obligatoire"));

        then(clientService).shouldHaveNoInteractions();
    }

    @Test
    void creerClientAvecUnTypeInconnuDoitRetourner400() throws Exception {
        given(clientService.creerClient(any(ClientCreateDto.class)))
                .willThrow(new IllegalArgumentException("Le type doit être PARTICULIER ou ENTREPRISE"));

        mvc.perform(post("/clients").contentType(MediaType.APPLICATION_JSON).content(nouveauClient))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erreur").value("Le type doit être PARTICULIER ou ENTREPRISE"));
    }

    @Test
    void creerClientChezUnConseillerPleinDoitRetourner400() throws Exception {
        given(clientService.creerClient(any(ClientCreateDto.class)))
                .willThrow(new MetierException("Un conseiller ne peut pas gérer plus de 10 clients"));

        mvc.perform(post("/clients").contentType(MediaType.APPLICATION_JSON).content(nouveauClient))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erreur").value("Un conseiller ne peut pas gérer plus de 10 clients"));
    }

    @Test
    void lireClientDoitRetournerLeClient() throws Exception {
        given(clientService.lireClient(1L)).willReturn(Optional.of(dupont));

        mvc.perform(get("/clients/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ville").value("Paris"));
    }

    @Test
    void lireClientIntrouvableDoitRetourner404() throws Exception {
        given(clientService.lireClient(99L)).willReturn(Optional.empty());

        mvc.perform(get("/clients/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void modifierClientDoitRetournerLeClientModifie() throws Exception {
        ClientDto modifie = new ClientDto(
                1L, "Dupont", "Jean", "3 rue Neuve", "69001", "Lyon", "0601020304", "PARTICULIER");
        given(clientService.modifierClient(eq(1L), any(ClientUpdateDto.class))).willReturn(Optional.of(modifie));

        mvc.perform(
                        patch("/clients/1")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {
                                            "adresse": "3 rue Neuve",
                                            "codePostal": "69001",
                                            "ville": "Lyon"
                                        }
                                        """)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ville").value("Lyon"));

        then(clientService).should().modifierClient(1L, new ClientUpdateDto("3 rue Neuve", "69001", "Lyon", null));
    }

    @Test
    void modifierClientIntrouvableDoitRetourner404() throws Exception {
        given(clientService.modifierClient(eq(99L), any(ClientUpdateDto.class))).willReturn(Optional.empty());

        mvc.perform(patch("/clients/99").contentType(MediaType.APPLICATION_JSON).content("{\"ville\": \"Lyon\"}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void supprimerClientDoitRetourner204() throws Exception {
        given(clientService.supprimerClient(1L)).willReturn(true);

        mvc.perform(delete("/clients/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void supprimerClientIntrouvableDoitRetourner404() throws Exception {
        given(clientService.supprimerClient(99L)).willReturn(false);

        mvc.perform(delete("/clients/99"))
                .andExpect(status().isNotFound());
    }
}
