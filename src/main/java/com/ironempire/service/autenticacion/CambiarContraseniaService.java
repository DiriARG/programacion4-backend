package com.ironempire.service.autenticacion;

import com.ironempire.dto.request.autenticacion.CambiarContraseniaRequest;
import com.ironempire.exception.ContraseniaActualIncorrectaException;
import com.ironempire.exception.RecursoInvalidoException;
import com.ironempire.exception.RecursoNoEncontradoException;
import com.ironempire.model.Usuario;
import com.ironempire.repository.JpaUsuarioRepository;
import lombok.RequiredArgsConstructor;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CambiarContraseniaService {

    private final JpaUsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public void cambiarContrasenia(
            CambiarContraseniaRequest request,
            String email) {

        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new RecursoNoEncontradoException("No se encontró el usuario autenticado."));

        /*
         * Se verifica que la contraseña actual coincida con la almacenada.
         * La utilización de "matches" es porque compara una contraseña en texto plano
         * contra un hash guardado en la BD:
         * 1 - Extrae del hash almacenado (usuario.getPasswordHash()) la salt (valor
         * aleatorio que se mezcla con la contraseña antes de hashear para que dos
         * claves iguales no produzcan el mismo hash) y el costo (iteraciones internas
         * de cifrado que hace BCRypt).
         * 2 - Hashea la contraseña ingresada (request.getContraseniaActual()) aplicando
         * esa misma salt y el mismo costo.
         * 3 - Compara ambos resultados de forma segura.
         */
        if (!passwordEncoder.matches(
                request.getContraseniaActual(),
                usuario.getPasswordHash())) {

            throw new ContraseniaActualIncorrectaException();
        }

        // Evita errores al escribir la nueva contraseña.
        if (!request.getNuevaContrasenia()
                .equals(request.getConfirmarNuevaContrasenia())) {

            throw new RecursoInvalidoException("La nueva contraseña y su confirmación no coinciden.");
        }

        if (passwordEncoder.matches(
                request.getNuevaContrasenia(),
                usuario.getPasswordHash())) {

            throw new RecursoInvalidoException("La nueva contraseña debe ser diferente de la contraseña actual.");
        }

        // Se codifica la nueva contraseña antes de guardarla.
        usuario.setPasswordHash(passwordEncoder.encode(request.getNuevaContrasenia()));
        usuarioRepository.save(usuario);
    }
}
