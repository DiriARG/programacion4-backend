package com.ironempire.repository;

import com.ironempire.enums.Rol;
import com.ironempire.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

// JpaRepository proporciona operaciones básicas para trabajar con la entidad como findById(), findAll(), deleteById(), etc.
public interface JpaUsuarioRepository extends JpaRepository<Usuario, Long>, JpaSpecificationExecutor<Usuario> {
    /*
     * Acá se puede agregar métodos de busquedas personalizados.
     * La primera parte es la palabra clave: findBy, existsBy, countBy, deleteBy.
     * La segunda parte indica el campo de la entidad por el cual se realiza la
     * búsqueda y debe coincidir con el nombre de la variable, comenzando con
     * mayúscula.
     * Ejemplo: findByEmail("diri@gmail.com") busca un Usuario cuyo campo
     * "email" coincida con el valor recibido, que es un String.
     * Optional<Usuario> indica que puede existir un Usuario como resultado
     * de la búsqueda, o puede no existir.
     */
    Optional<Usuario> findByEmail(String email);

    Optional<Usuario> findByDni(String dni);

    boolean existsByEmail(String email);

    boolean existsByDni(String dni);

    boolean existsByRolAndActivoTrue(Rol rol);

    boolean existsByEmailAndIdNot(String email, Long id);

    boolean existsByDniAndIdNot(String dni, Long id);

    List<Usuario> findByRol(Rol rol);

    List<Usuario> findByRolAndActivoTrue(Rol rol);

    @Query("""
            SELECT u
            FROM Usuario u
            WHERE u.rol = :rol
              AND NOT EXISTS (
                  SELECT f.id
                  FROM FichaMedica f
                  WHERE f.alumno.id = u.id
              )
            ORDER BY u.apellido ASC, u.nombre ASC, u.id ASC
            """)
    List<Usuario> findUsuariosSinFichaMedicaPorRol(
            @Param("rol") Rol rol);

    @Query("""
            SELECT u
            FROM Usuario u
            WHERE u.rol = :rol
              AND EXISTS (
                  SELECT t.id
                  FROM Turno t
                  WHERE t.profesor.id = u.id
              )
            ORDER BY u.apellido ASC, u.nombre ASC, u.id ASC
            """)
    List<Usuario> findUsuariosConTurnosPorRol(@Param("rol") Rol rol);
}
