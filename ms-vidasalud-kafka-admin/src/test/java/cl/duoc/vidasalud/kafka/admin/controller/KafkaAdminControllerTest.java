package cl.duoc.vidasalud.kafka.admin.controller;

import cl.duoc.vidasalud.kafka.admin.dto.TopicRequest;
import cl.duoc.vidasalud.kafka.admin.service.KafkaAdminService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class KafkaAdminControllerTest {

    private KafkaAdminService service;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        service = mock(KafkaAdminService.class);
        mockMvc = MockMvcBuilders.standaloneSetup(new KafkaAdminController(service)).build();
    }

    @Test
    void listaTopicos() throws Exception {
        when(service.listTopics()).thenReturn(List.of("vidasalud.appointments.events"));

        mockMvc.perform(get("/api/kafka/topics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0]").value("vidasalud.appointments.events"));
    }

    @Test
    void creaTopico() throws Exception {
        mockMvc.perform(post("/api/kafka/topics")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"nuevo.topico\",\"partitions\":3,\"replicationFactor\":3}"))
                .andExpect(status().isCreated());

        verify(service).createTopic(any(TopicRequest.class));
    }

    @Test
    void modificaTopico() throws Exception {
        mockMvc.perform(put("/api/kafka/topics/nuevo.topico")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"configs\":{\"retention.ms\":\"86400000\"}}"))
                .andExpect(status().isOk());

        verify(service).updateTopic(org.mockito.ArgumentMatchers.eq("nuevo.topico"), any());
    }

    @Test
    void eliminaTopico() throws Exception {
        mockMvc.perform(delete("/api/kafka/topics/nuevo.topico"))
                .andExpect(status().isOk());

        verify(service).deleteTopic("nuevo.topico");
    }

    @Test
    void errorDelClusterSeTraduceA400() throws Exception {
        doThrow(new IllegalStateException("No se pudo eliminar el topico")).when(service).deleteTopic("x");

        mockMvc.perform(delete("/api/kafka/topics/x"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("No se pudo eliminar el topico"));
    }
}
