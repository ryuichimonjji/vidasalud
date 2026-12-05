package cl.duoc.vidasalud.bff.config;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.mock.http.client.MockClientHttpRequest;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import java.net.URI;
import java.time.Instant;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class BearerTokenForwardingInterceptorTest {

    private final BearerTokenForwardingInterceptor interceptor = new BearerTokenForwardingInterceptor();

    @AfterEach
    void limpiarContexto() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void reenviaElJwtDeLaPeticionEntrante() throws Exception {
        Jwt jwt = new Jwt("token-de-prueba", Instant.now(), Instant.now().plusSeconds(60),
                Map.of("alg", "none"), Map.of("sub", "usuario"));
        SecurityContextHolder.getContext().setAuthentication(new JwtAuthenticationToken(jwt));

        MockClientHttpRequest request = new MockClientHttpRequest(HttpMethod.GET, URI.create("http://localhost:8081/api/appointments"));
        ClientHttpRequestExecution execution = mock(ClientHttpRequestExecution.class);

        interceptor.intercept(request, new byte[0], execution);

        assertEquals("Bearer token-de-prueba", request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION));
        verify(execution).execute(request, new byte[0]);
    }

    @Test
    void sinAutenticacionNoAgregaEncabezado() throws Exception {
        MockClientHttpRequest request = new MockClientHttpRequest(HttpMethod.GET, URI.create("http://localhost:8081/api/appointments"));
        ClientHttpRequestExecution execution = mock(ClientHttpRequestExecution.class);

        interceptor.intercept(request, new byte[0], execution);

        assertNull(request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION));
    }
}
