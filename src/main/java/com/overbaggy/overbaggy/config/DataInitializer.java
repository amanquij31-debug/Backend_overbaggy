package com.overbaggy.overbaggy.config;

import com.overbaggy.overbaggy.entity.Categoria;
import com.overbaggy.overbaggy.entity.Producto;
import com.overbaggy.overbaggy.entity.Rol;
import com.overbaggy.overbaggy.entity.Usuario;
import com.overbaggy.overbaggy.repository.CategoriaRepository;
import com.overbaggy.overbaggy.repository.ProductoRepository;
import com.overbaggy.overbaggy.repository.UsuarioRepository;
import java.math.BigDecimal;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final CategoriaRepository categoriaRepository;
    private final ProductoRepository productoRepository;
    private final PasswordEncoder passwordEncoder;
    private final String adminUsername;
    private final String adminPassword;
    private final boolean sembrarCatalogo;

    public DataInitializer(UsuarioRepository usuarioRepository, CategoriaRepository categoriaRepository,
                           ProductoRepository productoRepository, PasswordEncoder passwordEncoder,
                           @Value("${app.admin.username}") String adminUsername,
                           @Value("${app.admin.password}") String adminPassword,
                           @Value("${app.seed.enabled:true}") boolean sembrarCatalogo) {
        this.usuarioRepository = usuarioRepository;
        this.categoriaRepository = categoriaRepository;
        this.productoRepository = productoRepository;
        this.passwordEncoder = passwordEncoder;
        this.adminUsername = adminUsername;
        this.adminPassword = adminPassword;
        this.sembrarCatalogo = sembrarCatalogo;
    }

    @Override
    public void run(String... args) {
        if (!usuarioRepository.existsByUsername(adminUsername)) {
            usuarioRepository.save(new Usuario(adminUsername, adminUsername + "@overbaggy.com",
                    passwordEncoder.encode(adminPassword), Rol.ADMIN));
        }
        // Catalogo de ejemplo con fotos (frontend/public/img). Solo si la base esta vacia.
        if (sembrarCatalogo && categoriaRepository.count() == 0 && productoRepository.count() == 0) {
            sembrarCatalogo();
        }
    }

    private void sembrarCatalogo() {
        Categoria camisas = new Categoria("Camisas", "Camisas, polos y camisetas");
        agregar(camisas, "Camisa escolar blanca", "Camisa blanca de manga corta con bolsillo", "39.90", 40, "camisa-escolar-blanca");
        agregar(camisas, "Camisa negra manga larga", "Camisa negra slim fit de manga larga", "119.90", 15, "camisa-negra-manga-larga");
        agregar(camisas, "Camiseta deportiva azul", "Camiseta deportiva azul de tela ligera", "129.90", 20, "camiseta-deportiva-azul");
        agregar(camisas, "Polo beige", "Polo beige de algodon con cuello", "49.90", 30, "polo-beige");
        categoriaRepository.save(camisas);

        Categoria pantalones = new Categoria("Pantalones", "Jeans, cargos y pantalones");
        agregar(pantalones, "Jean baggy negro", "Jean negro baggy de tiro amplio", "139.90", 25, "jean-baggy-negro");
        agregar(pantalones, "Pantalon cargo gris", "Pantalon cargo gris desgastado con bolsillos laterales", "159.90", 18, "pantalon-cargo-gris");
        agregar(pantalones, "Jean superbaggy negro", "Jean negro superbaggy de pierna ancha", "149.90", 22, "jean-superbaggy-negro");
        categoriaRepository.save(pantalones);
    }

    private void agregar(Categoria categoria, String nombre, String descripcion, String precio, int stock, String foto) {
        Producto producto = new Producto(nombre, descripcion, new BigDecimal(precio), stock, categoria);
        producto.setImagenUrl("/img/" + foto + ".webp");
        categoria.agregarProducto(producto);
    }
}
