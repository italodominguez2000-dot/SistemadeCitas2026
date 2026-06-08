package com.utp.clinica;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

// Este archivo es el "puente" entre la pantalla web y la base de datos.
// Recibe peticiones del navegador (como guardar un paciente) y responde con datos.
@RestController
@RequestMapping("/api/pacientes")
public class PacienteController {

    // Spring Boot inyecta automáticamente el repositorio para acceder a la BD
    @Autowired
    private PacienteRepository pacienteRepo;

    // -------------------------------------------------------
    // LISTAR TODOS LOS PACIENTES
    // Llamado cuando se abre la página de pacientes
    // URL: GET /api/pacientes
    // -------------------------------------------------------
    @GetMapping
    public List<Paciente> listarPacientes() {
        return pacienteRepo.findAll();
    }

    // -------------------------------------------------------
    // BUSCAR UN PACIENTE POR SU ID
    // Llamado cuando se hace clic en "Abrir Historia"
    // URL: GET /api/pacientes/{id}
    // -------------------------------------------------------
    @GetMapping("/{id}")
    public ResponseEntity<?> obtenerPaciente(@PathVariable Long id) {
        Optional<Paciente> paciente = pacienteRepo.findById(id);
        if (paciente.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(paciente.get());
    }

    // -------------------------------------------------------
    // BUSCAR PACIENTES POR DNI O HISTORIA CLÍNICA
    // Llamado cuando el usuario escribe en el buscador
    // URL: GET /api/pacientes/buscar?termino=xxxxx
    // -------------------------------------------------------
    @GetMapping("/buscar")
    public List<Paciente> buscarPacientes(@RequestParam String termino) {
        // Busca coincidencias en DNI o en el número de historia clínica
        return pacienteRepo.buscarPorDniOHistoria(termino);
    }

    // -------------------------------------------------------
    // REGISTRAR UN NUEVO PACIENTE
    // Llamado cuando el usuario hace clic en "GUARDAR EXPEDIENTE"
    // URL: POST /api/pacientes/registrar
    // -------------------------------------------------------
    @PostMapping("/registrar")
    public ResponseEntity<?> registrarPaciente(@RequestBody Paciente paciente) {

        // Validación básica: los campos obligatorios no deben estar vacíos
        if (paciente.getDni() == null || paciente.getDni().isBlank()) {
            return ResponseEntity.badRequest().body("El DNI es obligatorio.");
        }
        if (paciente.getNombres() == null || paciente.getNombres().isBlank()) {
            return ResponseEntity.badRequest().body("El nombre es obligatorio.");
        }
        if (paciente.getApellidos() == null || paciente.getApellidos().isBlank()) {
            return ResponseEntity.badRequest().body("Los apellidos son obligatorios.");
        }

        // Verificar que el DNI no esté ya registrado en la BD
        Optional<Paciente> existente = pacienteRepo.findByDni(paciente.getDni());
        if (existente.isPresent()) {
            // Si ya existe, devolvemos error 409 (Conflicto)
            return ResponseEntity.status(409).body("Ya existe un paciente con ese DNI.");
        }

        // Asignar estado inicial como ACTIVO
        paciente.setEstado("ACTIVO");

        // Autogenerar el número de Historia Clínica (ejemplo: HC-000001)
        long total = pacienteRepo.count() + 1;
        paciente.setNumeroHistoriaClinica(String.format("HC-%06d", total));

        // Guardar en la base de datos
        Paciente guardado = pacienteRepo.save(paciente);

        // Devolver el paciente guardado (con su ID y HC generados)
        return ResponseEntity.ok(guardado);
    }

    // -------------------------------------------------------
    // DESACTIVAR UN PACIENTE (BAJA LÓGICA)
    // No borra el registro, solo cambia su estado a INACTIVO
    // URL: PUT /api/pacientes/{id}/desactivar
    // -------------------------------------------------------
    @PutMapping("/{id}/desactivar")
    public ResponseEntity<?> desactivarPaciente(@PathVariable Long id) {
        // Buscar al paciente por su ID
        Optional<Paciente> pacienteOpt = pacienteRepo.findById(id);

        if (pacienteOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        // Cambiar el estado a INACTIVO y guardar
        Paciente paciente = pacienteOpt.get();
        paciente.setEstado("INACTIVO");
        pacienteRepo.save(paciente);

        return ResponseEntity.ok("Paciente desactivado correctamente.");
    }
}
