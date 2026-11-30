package com.ironempire.specification;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.springframework.data.jpa.domain.Specification;

import com.ironempire.dto.request.usuario.ConsultarUsuariosRequest;
import com.ironempire.enums.Rol;
import com.ironempire.model.Usuario;

import jakarta.persistence.criteria.Predicate;

public final class UsuarioSpecification {

    private UsuarioSpecification() {
    }

    public static Specification<Usuario> conFiltros(
            ConsultarUsuariosRequest filtros,
            Rol rol) {

        return (root, query, cb) -> {

            List<Predicate> predicados = new ArrayList<>();

            // Cada listado administrativo consulta un único rol.
            predicados.add(
                    cb.equal(root.get("rol"), rol));

            if (filtros.getActivo() != null) {

                predicados.add(
                        cb.equal(
                                root.get("activo"),
                                filtros.getActivo()));
            }

            if (filtros.getBusqueda() != null
                    && !filtros.getBusqueda().isBlank()) {

                String texto = escaparCaracteresLike(filtros.getBusqueda().trim().toLowerCase(Locale.ROOT));

                String patron = "%" + texto + "%";

                predicados.add(cb.or(
                        cb.like(
                                cb.lower(root.<String>get("nombre")),
                                patron,
                                '\\'),

                        cb.like(
                                cb.lower(root.<String>get("apellido")),
                                patron,
                                '\\'),

                        cb.like(
                                cb.lower(root.<String>get("dni")),
                                patron,
                                '\\'),

                        cb.like(
                                cb.lower(root.<String>get("email")),
                                patron,
                                '\\'),

                        cb.like(
                                cb.lower(root.<String>get("telefono")),
                                patron,
                                '\\'),

                        cb.like(
                                cb.concat(
                                        cb.concat(
                                                cb.lower(root.<String>get("nombre")),
                                                " "),
                                        cb.lower(root.<String>get("apellido"))),
                                patron,
                                '\\')));
            }

            return cb.and(predicados.toArray(new Predicate[0]));
        };
    }

    private static String escaparCaracteresLike(String valor) {

        return valor
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
    }
}
