package com.overbaggy.overbaggy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class ApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbc;

    @AfterEach
    void limpiar() {
        jdbc.update("DELETE FROM producto WHERE nombre LIKE 'TEST_%'");
        jdbc.update("DELETE FROM categoria WHERE nombre LIKE 'TEST_%'");
        jdbc.update("DELETE FROM usuario WHERE username LIKE 'test_%'");
    }

    private String tokenAdmin() throws Exception {
        String respuesta = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"admin\",\"password\":\"Admin123*\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(respuesta, "$.token");
    }

    private String registrarYObtenerToken(String username) throws Exception {
        String respuesta = mockMvc.perform(post("/api/auth/registro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"" + username + "\",\"email\":\"" + username
                                + "@correo.com\",\"password\":\"secreto123\"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(respuesta, "$.token");
    }

    private long crearCategoria(String token, String nombre) throws Exception {
        String respuesta = mockMvc.perform(post("/api/categorias")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"" + nombre + "\",\"descripcion\":\"categoria de prueba\"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(respuesta, "$.id")).longValue();
    }

    private long crearProducto(String token, String nombre, long categoriaId) throws Exception {
        String respuesta = mockMvc.perform(post("/api/productos")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"" + nombre + "\",\"descripcion\":\"prueba\",\"precio\":100.50,"
                                + "\"stock\":5,\"categoriaId\":" + categoriaId + "}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(respuesta, "$.id")).longValue();
    }

    private Long categoriaDelProducto(long productoId) {
        return jdbc.queryForObject("SELECT categoria_id FROM producto WHERE id = ?", Long.class, productoId);
    }

    @Test
    void sinToken_debeRetornar401() throws Exception {
        mockMvc.perform(get("/api/productos")).andExpect(status().isUnauthorized());
    }

    @Test
    void conTokenInvalido_debeRetornar401() throws Exception {
        mockMvc.perform(get("/api/productos").header("Authorization", "Bearer abc.def.ghi"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void registro_debeGuardarUsuarioConPasswordEncriptadaYRolUser() throws Exception {
        registrarYObtenerToken("test_registro");

        String password = jdbc.queryForObject(
                "SELECT password FROM usuario WHERE username = 'test_registro'", String.class);
        String rol = jdbc.queryForObject(
                "SELECT rol FROM usuario WHERE username = 'test_registro'", String.class);

        assertNotEquals("secreto123", password);
        assertTrue(password.startsWith("$2"));
        assertEquals("USER", rol);
    }

    @Test
    void login_debeDevolverJwtConTresPartes() throws Exception {
        assertEquals(3, tokenAdmin().split("\\.").length);
    }

    @Test
    void loginConPasswordIncorrecta_debeRetornar401() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"admin\",\"password\":\"incorrecta\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void usuarioConRolUser_puedeLeerPeroNoEscribir() throws Exception {
        String token = registrarYObtenerToken("test_lector");

        mockMvc.perform(get("/api/categorias").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/categorias")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"TEST_NO_PERMITIDA\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void admin_creaProductoEnCategoriaYSeGuardaLaRelacion() throws Exception {
        String token = tokenAdmin();
        long categoriaId = crearCategoria(token, "TEST_CAT_1");
        long productoId = crearProducto(token, "TEST_PROD_1", categoriaId);

        assertEquals(categoriaId, categoriaDelProducto(productoId));

        mockMvc.perform(get("/api/categorias/" + categoriaId + "/productos")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nombre").value("TEST_PROD_1"))
                .andExpect(jsonPath("$[0].categoriaNombre").value("TEST_CAT_1"));
    }

    @Test
    void admin_cambiaLaCategoriaDeUnProductoYSeActualiza() throws Exception {
        String token = tokenAdmin();
        long origen = crearCategoria(token, "TEST_CAT_ORIGEN");
        long destino = crearCategoria(token, "TEST_CAT_DESTINO");
        long productoId = crearProducto(token, "TEST_PROD_2", origen);

        mockMvc.perform(put("/api/productos/" + productoId + "/categoria/" + destino)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.categoriaId").value(destino));

        assertEquals(destino, categoriaDelProducto(productoId));
    }

    @Test
    void admin_creaCategoriaConProductosEnUnaSolaTransaccion() throws Exception {
        String token = tokenAdmin();

        String respuesta = mockMvc.perform(post("/api/categorias/con-productos")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"TEST_CAT_PADRE\",\"descripcion\":\"padre\",\"productos\":["
                                + "{\"nombre\":\"TEST_HIJO_1\",\"descripcion\":\"a\",\"precio\":10.00,\"stock\":1},"
                                + "{\"nombre\":\"TEST_HIJO_2\",\"descripcion\":\"b\",\"precio\":20.00,\"stock\":2}]}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        long categoriaId = ((Number) JsonPath.read(respuesta, "$.id")).longValue();

        Integer hijos = jdbc.queryForObject(
                "SELECT COUNT(*) FROM producto WHERE categoria_id = ?", Integer.class, categoriaId);
        assertEquals(2, hijos);
    }

    @Test
    void admin_mueveProductosEntreCategoriasYSeActualiza() throws Exception {
        String token = tokenAdmin();
        long origen = crearCategoria(token, "TEST_CAT_A");
        long destino = crearCategoria(token, "TEST_CAT_B");
        long p1 = crearProducto(token, "TEST_MOV_1", origen);
        long p2 = crearProducto(token, "TEST_MOV_2", origen);

        mockMvc.perform(put("/api/categorias/" + origen + "/mover-productos/" + destino)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.productosMovidos").value(2));

        assertEquals(destino, categoriaDelProducto(p1));
        assertEquals(destino, categoriaDelProducto(p2));
    }

    @Test
    void crearProductoConCategoriaInexistente_debeRetornar404YNoInsertar() throws Exception {
        String token = tokenAdmin();

        mockMvc.perform(post("/api/productos")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"TEST_HUERFANO\",\"descripcion\":\"x\",\"precio\":5.00,"
                                + "\"stock\":1,\"categoriaId\":999999}"))
                .andExpect(status().isNotFound());

        Integer filas = jdbc.queryForObject(
                "SELECT COUNT(*) FROM producto WHERE nombre = 'TEST_HUERFANO'", Integer.class);
        assertEquals(0, filas);
    }
}
