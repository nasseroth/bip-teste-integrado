package com.example.backend;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.example.backend.entity.Beneficio;
import com.example.backend.repository.BeneficioRepository;

@SpringBootTest
@AutoConfigureMockMvc
class BeneficioControllerTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private BeneficioRepository repository;

    @BeforeEach
    void setUp() {
        repository.deleteAll();
    }

    private Beneficio createBeneficio(String nome, BigDecimal valor) {
        Beneficio b = new Beneficio();
        b.setNome(nome);
        b.setDescricao("Desc " + nome);
        b.setValor(valor);
        b.setAtivo(true);
        return repository.save(b);
    }

    @Test
    void shouldListAll() throws Exception {
        createBeneficio("A", new BigDecimal("100.00"));
        createBeneficio("B", new BigDecimal("200.00"));

        mvc.perform(get("/api/v1/beneficios"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void shouldGetById() throws Exception {
        Beneficio b = createBeneficio("A", new BigDecimal("100.00"));

        mvc.perform(get("/api/v1/beneficios/" + b.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("A"));
    }

    @Test
    void shouldCreate() throws Exception {
        String json = """
                {"nome":"Novo","descricao":"Desc","valor":300.00,"ativo":true}
                """;

        mvc.perform(post("/api/v1/beneficios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nome").value("Novo"))
                .andExpect(jsonPath("$.valor").value(300.00));
    }

    @Test
    void shouldUpdate() throws Exception {
        Beneficio b = createBeneficio("Old", new BigDecimal("100.00"));
        String json = """
                {"nome":"Updated","descricao":"New Desc","valor":999.00,"ativo":true}
                """;

        mvc.perform(put("/api/v1/beneficios/" + b.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Updated"))
                .andExpect(jsonPath("$.valor").value(999.00));
    }

    @Test
    void shouldDelete() throws Exception {
        Beneficio b = createBeneficio("ToDelete", new BigDecimal("100.00"));

        mvc.perform(delete("/api/v1/beneficios/" + b.getId()))
                .andExpect(status().isNoContent());

        mvc.perform(get("/api/v1/beneficios/" + b.getId()))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldTransfer() throws Exception {
        Beneficio a = createBeneficio("A", new BigDecimal("1000.00"));
        Beneficio b = createBeneficio("B", new BigDecimal("500.00"));

        String json = String.format(
                """
                {"fromId":%d,"toId":%d,"amount":300.00}
                """, a.getId(), b.getId());

        mvc.perform(post("/api/v1/beneficios/transfer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk());

        mvc.perform(get("/api/v1/beneficios/" + a.getId()))
                .andExpect(jsonPath("$.valor").value(700.00));

        mvc.perform(get("/api/v1/beneficios/" + b.getId()))
                .andExpect(jsonPath("$.valor").value(800.00));
    }

    @Test
    void shouldRejectTransferInsufficientBalance() throws Exception {
        Beneficio a = createBeneficio("A", new BigDecimal("100.00"));
        Beneficio b = createBeneficio("B", new BigDecimal("500.00"));

        String json = String.format(
                """
                {"fromId":%d,"toId":%d,"amount":999.00}
                """, a.getId(), b.getId());

        mvc.perform(post("/api/v1/beneficios/transfer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isConflict());
    }

    @Test
    void shouldRejectTransferSameId() throws Exception {
        Beneficio a = createBeneficio("A", new BigDecimal("100.00"));

        String json = String.format(
                """
                {"fromId":%d,"toId":%d,"amount":10.00}
                """, a.getId(), a.getId());

        mvc.perform(post("/api/v1/beneficios/transfer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldRejectInvalidCreate() throws Exception {
        String json = """
                {"nome":"","valor":-1}
                """;

        mvc.perform(post("/api/v1/beneficios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }
}
