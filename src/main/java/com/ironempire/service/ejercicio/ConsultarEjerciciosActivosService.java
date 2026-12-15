package com.ironempire.service.ejercicio;

import com.ironempire.dto.response.ejercicio.EjercicioActivoResponse;
import com.ironempire.mapper.EjercicioMapper;
import com.ironempire.repository.JpaEjercicioRepository;
import lombok.RequiredArgsConstructor;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ConsultarEjerciciosActivosService {

    private final JpaEjercicioRepository ejercicioRepository;
    private final EjercicioMapper ejercicioMapper;

    @Transactional(readOnly = true)
    public List<EjercicioActivoResponse> consultarEjerciciosActivos() {

        return ejercicioRepository.findByActivoTrueOrderByNombreAscIdAsc()
                .stream()
                .map(ejercicioMapper::convertirAActivoResponse)
                .toList();
    }
}