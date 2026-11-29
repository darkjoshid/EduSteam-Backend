package com.example.demo.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;

class JwtUtilTest {

    private JwtUtil jwtUtil;

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil();
        ReflectionTestUtils.setField(jwtUtil, "secretKeyString",
                "0123456789012345678901234567890123456789");
        ReflectionTestUtils.setField(jwtUtil, "expirationTime", 3_600_000L);
    }

    @Test
    void generaYValidaTokenConRol() {
        String token = jwtUtil.generarToken("admin", "ADMIN");

        assertNotNull(token);
        assertTrue(jwtUtil.validarToken(token));
        assertEquals("admin", jwtUtil.obtenerUsuario(token));
        assertEquals("ADMIN", jwtUtil.obtenerRol(token));
    }

    @Test
    void rechazaTokenConFirmaInvalida() {
        assertFalse(jwtUtil.validarToken("abc.def.ghi"));
    }

    @Test
    void rechazaTokenExpirado() {
        ReflectionTestUtils.setField(jwtUtil, "expirationTime", -1_000L);
        String token = jwtUtil.generarToken("admin", "ADMIN");
        assertFalse(jwtUtil.validarToken(token));
    }
}
