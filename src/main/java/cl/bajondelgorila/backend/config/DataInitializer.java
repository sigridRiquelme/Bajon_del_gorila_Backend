
package cl.bajondelgorila.backend.config;

import cl.bajondelgorila.backend.model.Categoria;
import cl.bajondelgorila.backend.model.Producto;
import cl.bajondelgorila.backend.model.Usuario;

import cl.bajondelgorila.backend.repository.CategoriaRepository;
import cl.bajondelgorila.backend.repository.ProductoRepository;
import cl.bajondelgorila.backend.repository.UsuarioRepository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final CategoriaRepository categoriaRepository;
    private final ProductoRepository productoRepository;
    private final PasswordEncoder passwordEncoder;
    private final Path directorioImagenes;

    public DataInitializer(
        UsuarioRepository usuarioRepository,
        CategoriaRepository categoriaRepository,
        ProductoRepository productoRepository,
        PasswordEncoder passwordEncoder,
        @Value("${app.upload.productos-dir:uploads/productos}")
        String directorio
    ) {
        this.usuarioRepository = usuarioRepository;
        this.categoriaRepository = categoriaRepository;
        this.productoRepository = productoRepository;
        this.passwordEncoder = passwordEncoder;

        this.directorioImagenes = Paths.get(directorio)
            .toAbsolutePath()
            .normalize();
    }

    @Override
    public void run(String... args) throws Exception {

        crearAdministradorPrincipal();

        inicializarProductos();
    }


    // CREO EL ADMINISTRADOR PRINCIPAL SI NO EXISTE

    private void crearAdministradorPrincipal() {

        boolean existeAdminPrincipal =
            usuarioRepository
                .existsByAdministradorPrincipalTrue();

        if (!existeAdminPrincipal) {

            Usuario admin = new Usuario();

            admin.setNombre(
                "Administrador Principal"
            );

            admin.setCorreo(
                "admin@bajondelgorila.cl"
            );

            admin.setPassword(
                passwordEncoder.encode("admin123")
            );

            admin.setTelefono("");
            admin.setDireccion("");

            admin.setRol(
                "ADMINISTRADOR"
            );

            admin.setAdministradorPrincipal(
                true
            );

            usuarioRepository.save(admin);

            System.out.println(
                "Administrador principal creado correctamente"
            );
        }
    }


    // AGREGO LOS PRODUCTOS INICIALES

    private void inicializarProductos() throws IOException {

        Files.createDirectories(
            directorioImagenes
        );

        // BUSCO O CREO LAS CATEGORIAS

        Categoria papas = obtenerOCrearCategoria(
            "Papas fritas"
        );

        Categoria bebidas = obtenerOCrearCategoria(
            "Bebidas"
        );

        Categoria fajitas = obtenerOCrearCategoria(
            "Fajitas"
        );

        Categoria hamburguesas = obtenerOCrearCategoria(
            "Hamburguesas"
        );


        // AGREGO LAS PAPAS SUPREMAS

        crearProducto(
            "Papas Supremas",
            "Papas fritas con queso cheddar, tomate y carne",
            12000,
            papas,
            "papas-supremas.jpeg",
            true,
            10
        );


        // AGREGO LA BEBIDA EN LATA

        crearProducto(
            "Bebida en lata",
            "Bebida 350 ml",
            1500,
            bebidas,
            "bebidas.jpg",
            false,
            0
        );


        // AGREGO LA FAJITA ITALIANA

        crearProducto(
            "Fajita Italiana",
            "Tortilla rellena de carne, palta, tomate y mayonesa",
            6000,
            fajitas,
            "fajita-italiana.png",
            false,
            0
        );


        // AGREGO LA HAMBURGUESA GORILA

        crearProducto(
            "Hamburguesa Gorila",
            "Hamburguesa casera con 150 g de carne, queso cheddar, lechuga, tomate y cebolla morada",
            6000,
            hamburguesas,
            "gorila-burger.png",
            false,
            0
        );

        System.out.println(
            "Inicializacion de productos completada"
        );
    }


    // BUSCO LA CATEGORIA Y SI NO EXISTE LA CREO

    private Categoria obtenerOCrearCategoria(
        String nombre
    ) {

        return categoriaRepository
            .findByNombreIgnoreCase(nombre)
            .orElseGet(() -> {

                Categoria categoria = new Categoria();

                categoria.setNombre(nombre);

                return categoriaRepository.save(
                    categoria
                );
            });
    }


    // CREO EL PRODUCTO SOLO SI NO EXISTE

    private void crearProducto(
        String nombre,
        String descripcion,
        int precio,
        Categoria categoria,
        String nombreImagen,
        boolean promocion,
        int descuento
    ) throws IOException {

        if (
            productoRepository
                .existsByNombreIgnoreCase(nombre)
        ) {

            System.out.println(
                "Producto existente: " + nombre
            );

            return;
        }


        // COPIO LA IMAGEN DEL PRODUCTO

        copiarImagen(
            nombreImagen
        );


        // AGREGO LOS DATOS DEL PRODUCTO

        Producto producto = new Producto();

        producto.setNombre(
            nombre
        );

        producto.setDescripcion(
            descripcion
        );

        producto.setPrecio(
            precio
        );

        producto.setCategoria(
            categoria
        );

        producto.setStock(
            20
        );

        producto.setEstado(
            "ACTIVO"
        );

        producto.setPromocion(
            promocion
        );

        producto.setDescuento(
            descuento
        );


        // GUARDO LA RUTA DE LA IMAGEN

        producto.setImagen(
            "http://localhost:8080/api/v1/productos/imagenes/"
            + nombreImagen
        );


        // GUARDO EL PRODUCTO EN LA BASE DE DATOS

        productoRepository.save(
            producto
        );

        System.out.println(
            "Producto creado: " + nombre
        );
    }


    // COPIO LAS IMAGENES A LA CARPETA UPLOADS

    private void copiarImagen(
        String nombreArchivo
    ) throws IOException {

        Path destino = directorioImagenes.resolve(
            nombreArchivo
        );


        // SI LA IMAGEN YA EXISTE NO LA VUELVO A COPIAR

        if (Files.exists(destino)) {
            return;
        }


        // BUSCO LA IMAGEN EN LOS RECURSOS DEL PROYECTO

        ClassPathResource recurso =
            new ClassPathResource(
                "productos-iniciales/" + nombreArchivo
            );


        // COPIO LA IMAGEN A SU CARPETA DEFINITIVA

        try (
            var entrada = recurso.getInputStream()
        ) {

            Files.copy(
                entrada,
                destino,
                StandardCopyOption.REPLACE_EXISTING
            );
        }
    }
}
