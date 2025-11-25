package cl.toysescolar.backend.config;

import cl.toysescolar.backend.models.Product;
import cl.toysescolar.backend.models.Role;
import cl.toysescolar.backend.models.User;
import cl.toysescolar.backend.repositories.ProductRepository;
import cl.toysescolar.backend.repositories.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(UserRepository userRepository, ProductRepository productRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        userRepository.findByEmail("soyadmin@gmail.com").ifPresentOrElse(admin -> {
            boolean ok = false;
            try { ok = passwordEncoder.matches("123456", admin.getPassword()); } catch (Exception ignored) {}
            if (!ok) {
                admin.setPassword(passwordEncoder.encode("123456"));
            }
            admin.setRole(Role.ADMIN);
            admin.setLocked(false);
            userRepository.save(admin);
        }, () -> {
            User admin = User.builder()
                    .name("Administrador Principal")
                    .email("soyadmin@gmail.com")
                    .password(passwordEncoder.encode("123456"))
                    .rut("11111111-1")
                    .phone("987654321")
                    .role(Role.ADMIN)
                    .locked(false)
                    .build();
            userRepository.save(admin);
            System.out.println("✅ Admin creado: soyadmin@gmail.com / 123456");
        });

        if (!userRepository.existsByEmail("cliente@gmail.com")) {
            User client = User.builder()
                    .name("Cliente de Prueba")
                    .email("cliente@gmail.com")
                    .password(passwordEncoder.encode("123456"))
                    .rut("22222222-2")
                    .phone("912345678")
                    .role(Role.USER)
                    .locked(false)
                    .build();
            userRepository.save(client);
        }

        if (productRepository.count() == 0) {
            List<Product> products = List.of(
                    Product.builder().name("Cuaderno Universitario Colón").description("100 hojas, cuadros 7mm. ¡Indestructible!").price(1890).stock(100).category("Escolar").imageUrl("/Images/Cuaderno Colon.png").build(),
                    Product.builder().name("Lápiz Grafito HB Pack 6").description("Escribe suave, borra fácil. Clásico.").price(1200).stock(200).category("Escolar").imageUrl("/Images/Lapiz Grafito.png").build(),
                    Product.builder().name("Goma de Borrar Milan").description("No mancha, clásica goma de miga.").price(500).stock(150).category("Escolar").imageUrl("/Images/Goma borrar.png").build(),
                    Product.builder().name("Destacadores Pastel 4u").description("Para que tus apuntes brillen sin cegarte.").price(3990).stock(40).category("Escolar").imageUrl("/Images/Destacadores.png").build(),
                    Product.builder().name("Block de Dibujo 99").description("El clásico 1/8. Aguanta témpera y acuarela.").price(2990).stock(80).category("Escolar").imageUrl("/Images/Block de hojas.png").build(),

                    Product.builder().name("Mezclador Pintura").description("Plástico resistente 10 cavidades.").price(990).stock(100).category("Arte").imageUrl("/Images/Mezclador.png").build(),
                    Product.builder().name("Atril de Mesa Pequeño").description("Ideal para lienzos pequeños.").price(4990).stock(15).category("Arte").imageUrl("/Images/Atril arte.png").build(),
                    Product.builder().name("Caja Témperas 12 Colores").description("Colores surtidos lavables.").price(4500).stock(60).category("Arte").imageUrl("https://placehold.co/600x400/ea580c/ffffff?text=Temperas").build(),
                    Product.builder().name("Pinceles Surtidos Pack 5").description("Pelo suave.").price(3200).stock(30).category("Arte").imageUrl("https://placehold.co/600x400/ea580c/ffffff?text=Pinceles").build(),
                    Product.builder().name("Set Geometría Pro").description("Regla, escuadra, transportador.").price(2500).stock(50).category("Escolar").imageUrl("https://placehold.co/600x400/2563eb/ffffff?text=Geometria").build(),

                    Product.builder().name("Kit DIY Joyería").description("Crea tus propias joyas.").price(3500).stock(35).category("Juguetes").imageUrl("/Images/Kit DIY.png").build(),
                    Product.builder().name("Masa Mágica Arena").description("Arena kinética que no ensucia.").price(4200).stock(20).category("Juguetes").imageUrl("/Images/Masa Arena.png").build(),
                    Product.builder().name("Plasticina 12 Barras").description("Crea monstruos o comida falsa.").price(2200).stock(90).category("Juguetes").imageUrl("/Images/Plasticina.png").build(),
                    Product.builder().name("Slime Galáctico").description("Viscoso y brillante.").price(1500).stock(40).category("Juguetes").imageUrl("https://placehold.co/600x400/9333ea/ffffff?text=Slime").build(),
                    Product.builder().name("Rompecabezas Mapamundi").description("100 piezas educativas.").price(4800).stock(25).category("Juguetes").imageUrl("https://placehold.co/600x400/9333ea/ffffff?text=Puzzle").build()
            );
            productRepository.saveAll(products);
            System.out.println("✅ Productos iniciales cargados.");
        } else {
            System.out.println("⚡ La base de datos ya tiene productos. No se hicieron cambios.");
        }
    }
}