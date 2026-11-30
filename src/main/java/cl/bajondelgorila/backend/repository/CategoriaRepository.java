
package cl.bajondelgorila.backend.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import cl.bajondelgorila.backend.model.Categoria;

public interface CategoriaRepository
    extends JpaRepository<Categoria, Long> {

    // BUSCA UNA CATEGORIA SIN IMPORTAR MAYUSCULAS
    Optional<Categoria> findByNombreIgnoreCase(
        String nombre
    );
}
