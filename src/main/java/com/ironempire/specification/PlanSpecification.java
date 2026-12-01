package com.ironempire.specification;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.springframework.data.jpa.domain.Specification;

import com.ironempire.dto.request.plan.ConsultarPlanesRequest;
import com.ironempire.model.Plan;

import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.ListJoin;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;

public final class PlanSpecification {

    private PlanSpecification() {
    }

    public static Specification<Plan> conFiltros(
            ConsultarPlanesRequest filtros) {

        return (root, query, cb) -> {

            List<Predicate> predicados = new ArrayList<>();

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

                Subquery<Long> subconsultaBeneficios = query.subquery(Long.class);

                Root<Plan> planConBeneficio = subconsultaBeneficios.from(Plan.class);

                /*
                 * Se realiza un INNER JOIN sobre la colección de elementos "beneficios"
                 * (List<String>) del plan.
                 * Se usa "joinList" porque justamente la colección es una List.
                 */
                ListJoin<Plan, String> beneficio = planConBeneficio.joinList("beneficios", JoinType.INNER);

                subconsultaBeneficios
                        .select(planConBeneficio.<Long>get("id"))
                        .where(
                                cb.equal(
                                        planConBeneficio.get("id"),
                                        root.get("id")),

                                cb.like(
                                        cb.lower(beneficio),
                                        patron,
                                        '\\'));

                predicados.add(cb.or(
                        cb.like(
                                cb.lower(root.<String>get("nombre")),
                                patron,
                                '\\'),

                        cb.like(
                                cb.lower(root.<String>get("descripcion")),
                                patron,
                                '\\'),

                        // Verdadero si existe al menos un beneficio del plan que cumpla la subconsulta.
                        cb.exists(subconsultaBeneficios)));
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
