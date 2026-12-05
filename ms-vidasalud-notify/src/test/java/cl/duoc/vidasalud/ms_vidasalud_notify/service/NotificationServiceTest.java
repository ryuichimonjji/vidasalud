package cl.duoc.vidasalud.ms_vidasalud_notify.service;

import cl.duoc.vidasalud.ms_vidasalud_notify.event.AppointmentEvent;
import cl.duoc.vidasalud.ms_vidasalud_notify.model.AppointmentStatus;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class NotificationServiceTest {

    private final NotificationService service = new NotificationService();

    private AppointmentEvent validEvent() {
        AppointmentEvent event = new AppointmentEvent();
        event.setId(1L);
        event.setPatientId("11111111-1");
        event.setServiceId("PEDIATRIA");
        event.setStatus(AppointmentStatus.SOLICITADA);
        return event;
    }

    @Test
    void eventoValidoSeNotificaSinError() {
        assertDoesNotThrow(() -> service.sendNotification(validEvent()));
    }

    @Test
    void eventoSinIdSeRechazaParaIrALaDlq() {
        AppointmentEvent event = validEvent();
        event.setId(null);
        assertThrows(IllegalArgumentException.class, () -> service.sendNotification(event));
    }

    @Test
    void eventoSinEstadoSeRechaza() {
        AppointmentEvent event = validEvent();
        event.setStatus(null);
        assertThrows(IllegalArgumentException.class, () -> service.sendNotification(event));
    }
}
