package com.ejemplo.rest.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class JwtUtilTest {

    private JwtUtil jwtUtil;

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil();
    }

    @Test
    void generarToken_debeRetornarTokenNoNulo() {
        String token = jwtUtil.generarToken("usuario1");

        assertThat(token).isNotNull();
        assertThat(token).isNotBlank();
    }

    @Test
    void extraerUsername_debeRetornarElUsernameCorrect() {
        String token = jwtUtil.generarToken("usuario1");

        String username = jwtUtil.extraerUsername(token);

        assertThat(username).isEqualTo("usuario1");
    }

    @Test
    void esValido_conTokenBienFormado_debeRetornarTrue() {
        String token = jwtUtil.generarToken("usuario1");

        assertThat(jwtUtil.esValido(token)).isTrue();
    }

    @Test
    void esValido_conTokenMalFormado_debeRetornarFalse() {
        assertThat(jwtUtil.esValido("esto.no.es.un.token")).isFalse();
    }

    @Test
    void esValido_conTokenVacio_debeRetornarFalse() {
        assertThat(jwtUtil.esValido("")).isFalse();
    }

    @Test
    void generarToken_dosUsuariosDiferentes_debenTenerTokensDiferentes() {
        String tokenA = jwtUtil.generarToken("usuarioA");
        String tokenB = jwtUtil.generarToken("usuarioB");

        assertThat(tokenA).isNotEqualTo(tokenB);
    }
}
