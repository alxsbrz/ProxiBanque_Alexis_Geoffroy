package org.formation.proxibanque.controller;

import org.formation.proxibanque.dto.ClientCreateDto;
import org.formation.proxibanque.dto.ClientDto;
import org.formation.proxibanque.dto.ClientUpdateDto;
import org.formation.proxibanque.exception.IntrouvableException;
import org.formation.proxibanque.exception.LimiteClientsException;
import org.formation.proxibanque.service.ClientService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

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
    void creerClientAvecCorpsInvalideDoitRetourner400() throws Exception {
        mvc.perform(
                        post("/clients")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        """
                                                {
                                                    "prenom": "Jean",
                                                    "type": "AUTRE"
                                                }
                                                """
                                )
                )
                .andDo(print())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.conseillerId").value("Le conseiller est obligatoire"))
                .andExpect(jsonPath("$.nom").value("Le nom est obligatoire"))
                .andExpect(jsonPath("$.type").value("Le type doit être PARTICULIER ou ENTREPRISE"));
    }

    @Test
    void creerClientChezUnConseillerPleinDoitRetourner400() throws Exception {
        given(clientService.creerClient(any(ClientCreateDto.class)))
                .willThrow(new LimiteClientsException("Un conseiller ne peut pas gérer plus de 10 clients"));

        mvc.perform(post("/clients").contentType(MediaType.APPLICATION_JSON).content(nouveauClient))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erreur").value("Un conseiller ne peut pas gérer plus de 10 clients"));
    }

    @Test
    void lireClientDoitRetournerLeClient() throws Exception {
        given(clientService.lireClient(1L)).willReturn(dupont);

        mvc.perform(get("/clients/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ville").value("Paris"));
    }

    @Test
    void lireClientIntrouvableDoitRetourner404() throws Exception {
        given(clientService.lireClient(99L)).willThrow(new IntrouvableException("Client introuvable : 99"));

        mvc.perform(get("/clients/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.erreur").value("Client introuvable : 99"));
    }

    @Test
    void modifierClientDoitRetournerLeClientModifie() throws Exception {
        ClientDto modifie = new ClientDto(
                1L, "Dupont", "Jean", "3 rue Neuve", "69001", "Lyon", "0601020304", "PARTICULIER");
        given(clientService.modifierClient(eq(1L), any(ClientUpdateDto.class))).willReturn(modifie);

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
    void supprimerClientDoitRetourner204() throws Exception {
        mvc.perform(delete("/clients/1"))
                .andExpect(status().isNoContent());

        then(clientService).should().supprimerClient(1L);
    }
}
