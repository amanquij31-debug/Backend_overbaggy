package com.overbaggy.overbaggy.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.overbaggy.overbaggy.entity.Rol;
import com.overbaggy.overbaggy.entity.Usuario;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;

class JwtServiceTest {

    private static final String SECRETO = "clave-de-prueba-con-mas-de-treinta-y-dos-caracteres-123";

    private final UsuarioDetails usuario =
            new UsuarioDetails(new Usuario("carlos", "carlos@correo.com", "hash", Rol.USER));

    @Test
    void generarToken_debeTenerTresPartesYContenerElUsuario() {
        JwtService jwtService = new JwtService(SECRETO, 60000);

        String token = jwtService.generarToken(usuario);

        assertEquals(3, token.split("\\.").length);
        assertEquals("carlos", jwtService.extraerUsername(token));
        assertTrue(jwtService.esValido(token, usuario));
    }

    @Test
    void tokenAlterado_debeSerRechazado() {
        JwtService jwtService = new JwtService(SECRETO, 60000);
        String token = jwtService.generarToken(usuario);

        assertThrows(JwtException.class, () -> jwtService.extraerUsername(token + "x"));
    }

    @Test
    void tokenFirmadoConOtraClave_debeSerRechazado() {
        String token = new JwtService(SECRETO, 60000).generarToken(usuario);
        JwtService otro = new JwtService("otra-clave-distinta-con-mas-de-treinta-y-dos-caracteres", 60000);

        assertThrows(JwtException.class, () -> otro.extraerUsername(token));
    }

    @Test
    void tokenExpirado_debeSerRechazado() {
        JwtService jwtService = new JwtService(SECRETO, -1000);
        String token = jwtService.generarToken(usuario);

        assertThrows(JwtException.class, () -> jwtService.esValido(token, usuario));
    }

    @Test
    void tokenDeOtroUsuario_noDebeSerValido() {
        JwtService jwtService = new JwtService(SECRETO, 60000);
        String token = jwtService.generarToken(usuario);
        UsuarioDetails otro = new UsuarioDetails(new Usuario("maria", "maria@correo.com", "hash", Rol.USER));

        assertFalse(jwtService.esValido(token, otro));
    }
}
