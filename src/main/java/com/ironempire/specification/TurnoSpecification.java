package com.ironempire.specification;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.springframework.data.jpa.domain.Specification;

import com.ironempire.dto.request.turno.ConsultarTurnosRequest;
import com.ironempire.enums.DiaSemana;
import com.ironempire.model.Turno;

import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Predicate;

public final class TurnoSpecification {

    private TurnoSpecification() {
    }

    public static Specification<Turno> conFiltros(
            ConsultarTurnosRequest filtros) {

        return (root, query, cb) -> {

            List<Predicate> predicados = new ArrayList<>();

            if (filtros.getActivo() != null) {

                predicados.add(
                        cb.equal(
                                root.get("activo"),
                                filtros.getActivo()));
            }

            if (filtros.getDiaSemana() != null) {

                predicados.add(
                        cb.equal(
                                root.get("diaSemana"),
                                filtros.getDiaSemana()));
            }

            /*
             * Si se seleccionó un profesor, se agrega un filtro para obtener únicamente los
             * turnos que le pertenecen.
             */
            if (filtros.getProfesorId() != null) {

                predicados.add(
                        cb.equal(
                                /*
                                 * Se accede a la relación profesor de la entidad Turno y se obtiene el id del
                                 * profe.
                                 */
                                root.get("profesor").get("id"),
                                filtros.getProfesorId()));
            }

            if (filtros.getBusqueda() != null
                    && !filtros.getBusqueda().isBlank()) {

                String texto = escaparCaracteresLike(filtros.getBusqueda().trim().toLowerCase(Locale.ROOT));

                String patron = "%" + texto + "%";

                predicados.add(
                        cb.like(
                                cb.lower(root.<String>get("nombreClase")),
                                patron,
                                '\\'));
            }

            return cb.and(predicados.toArray(new Predicate[0]));
        };
    }

    /*
     * Esta Specification no agrega condiciones para filtrar turnos.
     * Su única responsabilidad es establecer el ordenamiento.
     */
    public static Specification<Turno> ordenarPorDiaNatural() {

        return (root, query, cb) -> {

            /*
             * Al paginar, Spring Data JPA ejecuta dos consultas: los registros de la página
             * (ej los primeros 10 turnos que cumplen los filtros) y la cantidad total de
             * registros (COUNT). El método "query.getResultType()" es el que permite
             * conocer el tipo de reusltado que tendrá la consulta.
             * Si el resultado es Long o long, es la consulta de conteo, ahí no se ordena
             * nada.
             * En una consulta normal será Turno.class, ahí se aplica el ordenamiento.
             */
            if (!Long.class.equals(query.getResultType())
                    && !long.class.equals(query.getResultType())) {

                /*
                 * Se construye una expresión CASE que asigna un número a cada día de la semana.
                 * Expression<Integer> encapsula este calculo para que la bd lo evalúe al
                 * ejecutar la consulta (en el orderBy).
                 * DiaSemana es el tipo de atributo que se esta evaluando.
                 * Integer es el tipo de los valores que devuelve cada condición.
                 */
                Expression<Integer> ordenDia = cb.<DiaSemana, Integer>selectCase(
                        root.<DiaSemana>get("diaSemana"))

                        .when(DiaSemana.LUNES, 1)
                        .when(DiaSemana.MARTES, 2)
                        .when(DiaSemana.MIERCOLES, 3)
                        .when(DiaSemana.JUEVES, 4)
                        .when(DiaSemana.VIERNES, 5)
                        .when(DiaSemana.SABADO, 6)
                        .when(DiaSemana.DOMINGO, 7);

                query.orderBy(
                        cb.asc(ordenDia),
                        cb.asc(root.get("horaInicio")),
                        cb.asc(root.get("id")));
            }

            /*
             * cb.conjunction() genera un predicado que siempre es verdadero,
             * por lo que no modifica los filtros existentes al combinarse
             * mediante ".and()" --> esto se hace en ConsultarTurnoService.
             */
            return cb.conjunction();
        };
    }

    private static String escaparCaracteresLike(String valor) {

        return valor
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
    }
}
