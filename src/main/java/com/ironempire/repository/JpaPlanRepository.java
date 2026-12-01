package com.ironempire.repository;

import com.ironempire.model.Plan;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface JpaPlanRepository extends JpaRepository<Plan, Long>, JpaSpecificationExecutor<Plan> {
    boolean existsByNombreIgnoreCase(String nombre);

    List<Plan> findByActivoTrue();
}
