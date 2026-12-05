package cl.duoc.vidasalud.ms_vidasalud_rabbitmq_admin.service;

import cl.duoc.vidasalud.ms_vidasalud_rabbitmq_admin.dto.BindingRequest;
import cl.duoc.vidasalud.ms_vidasalud_rabbitmq_admin.dto.ExchangeRequest;
import cl.duoc.vidasalud.ms_vidasalud_rabbitmq_admin.dto.QueueRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.Exchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.core.RabbitAdmin;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class RabbitAdminServiceTest {

    private RabbitAdmin rabbitAdmin;
    private RabbitAdminService service;

    @BeforeEach
    void setUp() {
        rabbitAdmin = mock(RabbitAdmin.class);
        service = new RabbitAdminService(rabbitAdmin);
    }

    @Test
    void creaColaSimple() {
        QueueRequest request = new QueueRequest();
        request.setName("cola.simple");

        service.createQueue(request);

        verify(rabbitAdmin, times(1)).declareQueue(any(Queue.class));
        verify(rabbitAdmin, never()).declareExchange(any(Exchange.class));
    }

    @Test
    void creaColaConDlqDeclaraDlxDlqYBinding() {
        QueueRequest request = new QueueRequest();
        request.setName("cola.con.dlq");
        request.setDeadLetterQueue("cola.con.dlq.dead");

        service.createQueue(request);

        verify(rabbitAdmin, times(2)).declareQueue(any(Queue.class)); // DLQ + cola principal
        verify(rabbitAdmin).declareExchange(any(Exchange.class));      // DLX
        verify(rabbitAdmin).declareBinding(any(Binding.class));
    }

    @Test
    void eliminarColaInexistenteLanzaError() {
        when(rabbitAdmin.deleteQueue("no-existe")).thenReturn(false);
        assertThrows(IllegalArgumentException.class, () -> service.deleteQueue("no-existe"));
    }

    @Test
    void eliminaColaExistente() {
        when(rabbitAdmin.deleteQueue("cola")).thenReturn(true);
        service.deleteQueue("cola");
        verify(rabbitAdmin).deleteQueue("cola");
    }

    @Test
    void creaExchangeTopic() {
        ExchangeRequest request = new ExchangeRequest();
        request.setName("ex.topic");
        request.setType("topic");

        service.createExchange(request);

        verify(rabbitAdmin).declareExchange(any(Exchange.class));
    }

    @Test
    void tipoDeExchangeInvalidoSeRechaza() {
        ExchangeRequest request = new ExchangeRequest();
        request.setName("ex.malo");
        request.setType("inexistente");

        assertThrows(IllegalArgumentException.class, () -> service.createExchange(request));
        verify(rabbitAdmin, never()).declareExchange(any(Exchange.class));
    }

    @Test
    void eliminarExchangeInexistenteLanzaError() {
        when(rabbitAdmin.deleteExchange(anyString())).thenReturn(false);
        assertThrows(IllegalArgumentException.class, () -> service.deleteExchange("x"));
    }

    @Test
    void creaYEliminaBinding() {
        BindingRequest request = new BindingRequest();
        request.setQueue("cola");
        request.setExchange("ex");
        request.setRoutingKey("clave");

        service.createBinding(request);
        service.deleteBinding(request);

        verify(rabbitAdmin).declareBinding(any(Binding.class));
        verify(rabbitAdmin).removeBinding(any(Binding.class));
    }
}
