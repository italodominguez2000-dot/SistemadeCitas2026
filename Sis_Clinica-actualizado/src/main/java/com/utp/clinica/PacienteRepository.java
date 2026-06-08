package com.utp.clinica;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

// Este archivo le dice a Spring Boot cómo consultar la tabla "pacientes" en la BD.
// JpaRepository ya incluye operaciones básicas: guardar, listar, buscar por ID, eliminar.
// Aquí solo agregamos las búsquedas personalizadas que necesitamos.
@Repository
public interface PacienteRepository extends JpaRepository<Paciente, Long> {

    // Busca un paciente por su DNI exacto (usado para verificar duplicados)
    Optional<Paciente> findByDni(String dni);

    // Busca pacientes cuyo DNI o Historia Clínica contengan el texto buscado
    // LIKE '%termino%' significa "que contenga ese texto en cualquier posición"
    @Query("SELECT p FROM Paciente p WHERE " +
           "LOWER(p.dni) LIKE LOWER(CONCAT('%', :termino, '%')) OR " +
           "LOWER(p.numeroHistoriaClinica) LIKE LOWER(CONCAT('%', :termino, '%'))")
    List<Paciente> buscarPorDniOHistoria(@Param("termino") String termino);
}
