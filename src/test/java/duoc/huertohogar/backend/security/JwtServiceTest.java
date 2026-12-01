package duoc.huertohogar.backend.security;

import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtServiceTest {

    private static final String SECRETO =
            "VGVzdC1IdWVydG9Ib2dhci1DbGF2ZS1KV1QtUGFyYS1QcnVlYmFzLVVuaXRhcmlhcy0yMDI2IQ==";

    private final JwtService jwtService = new JwtService(SECRETO, 60_000);

    private UserDetails usuario(String email) {
        return User.withUsername(email).password("x").roles("USER").build();
    }

    @Test
    void generaTokenYExtraeElEmail() {
        String token = jwtService.generarToken(usuario("ana@correo.cl"));

        assertEquals("ana@correo.cl", jwtService.extraerUsername(token));
        assertTrue(jwtService.esTokenValido(token, usuario("ana@correo.cl")));
    }

    @Test
    void tokenDeOtroUsuarioNoEsValido() {
        String token = jwtService.generarToken(usuario("ana@correo.cl"));

        assertFalse(jwtService.esTokenValido(token, usuario("otro@correo.cl")));
    }

    @Test
    void tokenExpiradoNoEsValido() {
        JwtService conTokenVencido = new JwtService(SECRETO, -1_000);
        String token = conTokenVencido.generarToken(usuario("ana@correo.cl"));

        assertFalse(conTokenVencido.esTokenValido(token, usuario("ana@correo.cl")));
    }

    @Test
    void tokenAlteradoNoEsValido() {
        String token = jwtService.generarToken(usuario("ana@correo.cl"));
        String alterado = token.substring(0, token.length() - 3) + "abc";

        assertFalse(jwtService.esTokenValido(alterado, usuario("ana@correo.cl")));
    }

    @Test
    void tokenFirmadoConOtraClaveNoEsValido() {
        JwtService otraClave = new JwtService(
                "T3RyYS1DbGF2ZS1Db21wbGV0YW1lbnRlLURpc3RpbnRhLVBhcmEtRmlybWFyLUpXVC0yMDI2", 60_000);
        String token = otraClave.generarToken(usuario("ana@correo.cl"));

        assertFalse(jwtService.esTokenValido(token, usuario("ana@correo.cl")));
    }
}
