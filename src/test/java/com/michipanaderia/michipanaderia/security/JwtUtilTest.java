package com.michipanaderia.michipanaderia.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Base64;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

class JwtUtilTest {

    private static final String SECRET_DE_PRUEBA = Base64.getEncoder()
            .encodeToString("clave-de-prueba-solo-para-tests-32bytes!!".getBytes());

    private JwtUtil jwtUtil;

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil();
        ReflectionTestUtils.setField(jwtUtil, "secret", SECRET_DE_PRUEBA);
        ReflectionTestUtils.setField(jwtUtil, "expiration", 900000L);
        ReflectionTestUtils.setField(jwtUtil, "refreshExpiration", 604800000L);
    }

    @Test
    void accessToken_contieneEmailYRol() {
        String token = jwtUtil.generarAccessToken("ana@correo.cl", "ROLE_CLIENTE");

        assertTrue(jwtUtil.validarToken(token));
        assertEquals("ana@correo.cl", jwtUtil.extraerEmail(token));
        assertEquals("ROLE_CLIENTE", jwtUtil.extraerRol(token));
    }

    @Test
    void accessToken_noEsRefreshToken() {
        String token = jwtUtil.generarAccessToken("ana@correo.cl", "ROLE_CLIENTE");

        assertFalse(jwtUtil.esRefreshToken(token));
    }

    @Test
    void refreshToken_esRefreshToken() {
        String token = jwtUtil.generarRefreshToken("ana@correo.cl", "ROLE_CLIENTE");

        assertTrue(jwtUtil.validarToken(token));
        assertTrue(jwtUtil.esRefreshToken(token));
    }

    @Test
    void tokenAlterado_noEsValido() {
        String tokenCliente = jwtUtil.generarAccessToken("ana@correo.cl", "ROLE_CLIENTE");
        String tokenAdmin = jwtUtil.generarAccessToken("ana@correo.cl", "ROLE_ADMIN");

        // Se conserva la firma original pero se cambia el payload por el de un token con rol de administrador
        String[] cliente = tokenCliente.split("\\.");
        String[] admin = tokenAdmin.split("\\.");
        String tokenManipulado = cliente[0] + "." + admin[1] + "." + cliente[2];

        assertFalse(jwtUtil.validarToken(tokenManipulado));
    }

    @Test
    void tokenExpirado_noEsValido() {
        ReflectionTestUtils.setField(jwtUtil, "expiration", -1000L);
        String token = jwtUtil.generarAccessToken("ana@correo.cl", "ROLE_CLIENTE");

        assertFalse(jwtUtil.validarToken(token));
    }

    @Test
    void tokenFirmadoConOtroSecreto_noEsValido() {
        JwtUtil otro = new JwtUtil();
        String otroSecreto = Base64.getEncoder()
                .encodeToString("otra-clave-distinta-para-el-test-!!".getBytes());
        ReflectionTestUtils.setField(otro, "secret", otroSecreto);
        ReflectionTestUtils.setField(otro, "expiration", 900000L);
        ReflectionTestUtils.setField(otro, "refreshExpiration", 604800000L);

        String tokenFalso = otro.generarAccessToken("ana@correo.cl", "ROLE_ADMIN");

        assertFalse(jwtUtil.validarToken(tokenFalso));
    }
}