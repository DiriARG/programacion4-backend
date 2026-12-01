package com.ironempire.service.usuario;

import com.ironempire.dto.request.usuario.ConsultarUsuariosRequest;
import com.ironempire.dto.response.usuario.AlumnoDisponibleResponse;
import com.ironempire.dto.response.usuario.ProfesorConTurnosResponse;
import com.ironempire.dto.response.usuario.ProfesorDisponibleResponse;
import com.ironempire.dto.response.usuario.UsuarioListadoPageResponse;
import com.ironempire.dto.response.usuario.UsuarioResponse;
import com.ironempire.enums.Rol;
import com.ironempire.mapper.UsuarioMapper;
import com.ironempire.model.Usuario;
import com.ironempire.repository.JpaUsuarioRepository;
import com.ironempire.specification.UsuarioSpecification;

import lombok.RequiredArgsConstructor;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ConsultarUsuarioService {

    private final ValidarUsuarioService validarUsuarioService;
    private final JpaUsuarioRepository usuarioRepository;
    private final UsuarioMapper usuarioMapper;

    /*
     * Consultas individuales.
     * "readOnly" indica que la transacción se utiliza para realizar operaciones
     * de lectura y no para modificar datos.
     */
    @Transactional(readOnly = true)
    public UsuarioResponse consultarAlumno(Long id) {
        return procesarConsulta(id, Rol.ALUMNO, "alumno");
    }

    @Transactional(readOnly = true)
    public UsuarioResponse consultarProfesor(Long id) {
        return procesarConsulta(id, Rol.PROFESOR, "profesor");
    }

    @Transactional(readOnly = true)
    public UsuarioResponse consultarAdminGestion(Long id) {
        return procesarConsulta(id, Rol.ADMIN_GESTION, "administrador de gestión");
    }

    // Listados.
    @Transactional(readOnly = true)
    public UsuarioListadoPageResponse consultarAlumnos(ConsultarUsuariosRequest filtros) {
        return procesarListado(Rol.ALUMNO, filtros);
    }

    @Transactional(readOnly = true)
    public UsuarioListadoPageResponse consultarProfesores(ConsultarUsuariosRequest filtros) {
        return procesarListado(Rol.PROFESOR, filtros);
    }

    @Transactional(readOnly = true)
    public UsuarioListadoPageResponse consultarAdministradoresGestion(ConsultarUsuariosRequest filtros) {
        return procesarListado(Rol.ADMIN_GESTION, filtros);
    }

    // Solamente activos.
    @Transactional(readOnly = true)
    public List<ProfesorDisponibleResponse> consultarProfesoresActivos() {

        return usuarioRepository.findByRolAndActivoTrue(Rol.PROFESOR)
                .stream()
                .map(usuarioMapper::convertirAProfesorDisponibleResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AlumnoDisponibleResponse> consultarAlumnosActivos() {

        return usuarioRepository.findByRolAndActivoTrue(Rol.ALUMNO)
                .stream()
                .map(usuarioMapper::convertirAAlumnoDisponibleResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ProfesorConTurnosResponse> consultarProfesoresConTurnos() {

        return usuarioRepository.findUsuariosConTurnosPorRol(Rol.PROFESOR)
                .stream()
                .map(usuarioMapper::convertirAProfesorConTurnosResponse)
                .toList();
    }

    private UsuarioResponse procesarConsulta(Long id, Rol rolEsperado, String nombreRecurso) {
        Usuario usuario = validarUsuarioService.validarUsuario(id, rolEsperado, nombreRecurso);

        return usuarioMapper.convertirAResponse(usuario);
    }

    private UsuarioListadoPageResponse procesarListado(
            Rol rol,
            ConsultarUsuariosRequest filtros) {

        Specification<Usuario> specification = UsuarioSpecification.conFiltros(filtros, rol);

        Sort orden = Sort.by(
                Sort.Order.asc("apellido"),
                Sort.Order.asc("nombre"),
                Sort.Order.asc("id"));

        Pageable pageable = PageRequest.of(
                filtros.getPage(),
                filtros.getSize(),
                orden);

        Page<Usuario> pagina = usuarioRepository.findAll(specification, pageable);

        Page<UsuarioResponse> paginaResponse = pagina.map(usuarioMapper::convertirAResponse);

        return new UsuarioListadoPageResponse(
                paginaResponse.getContent(),
                paginaResponse.getNumber(),
                paginaResponse.getSize(),
                paginaResponse.getTotalElements(),
                paginaResponse.getTotalPages(),
                paginaResponse.isFirst(),
                paginaResponse.isLast(),
                paginaResponse.isEmpty());
    }

}