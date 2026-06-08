package com.utp.clinica;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

// @Entity le dice a Spring Boot que esta clase representa una tabla en la BD
// @Table indica el nombre exacto de la tabla en MySQL: "pacientes"
@Entity
@Table(name = "pacientes")
@Data // Lombok genera automáticamente getters, setters, toString, etc.
public class Paciente {

    // Clave primaria de la tabla, se genera automáticamente (1, 2, 3...)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idPaciente;

    // El número de historia clínica es único por paciente (HC-000001, HC-000002...)
    @Column(unique = true)
    private String numeroHistoriaClinica;

    // El DNI también es único y obligatorio
    @Column(unique = true, nullable = false)
    private String dni;

    // Nombres y apellidos son obligatorios
    @Column(nullable = false)
    private String nombres;

    @Column(nullable = false)
    private String apellidos;

    // Fecha de nacimiento para calcular la edad del paciente
    private LocalDate fechaNacimiento;

    // Sexo biológico: 'M' (Masculino), 'F' (Femenino), 'OTRO'
    private String sexo;

    // Datos de contacto opcionales
    private String telefono;
    private String direccion;
    private String correo;

    // Alergias importantes para el médico (puede ser texto largo)
    @Column(columnDefinition = "TEXT")
    private String alergias;

    // Estado del paciente: ACTIVO o INACTIVO (nunca borramos, solo desactivamos)
    private String estado = "ACTIVO";

    // Fecha y hora exacta en que se registró el paciente en el sistema
    private LocalDateTime fechaRegistro;

    // -------------------------------------------------------
    // GETTERS Y SETTERS MANUALES
    // Se declaran manualmente para asegurar que el compilador
    // los encuentre aunque Lombok falle en este entorno.
    // -------------------------------------------------------

    public Long getIdPaciente() { return idPaciente; }
    public void setIdPaciente(Long idPaciente) { this.idPaciente = idPaciente; }

    public String getNumeroHistoriaClinica() { return numeroHistoriaClinica; }
    public void setNumeroHistoriaClinica(String numeroHistoriaClinica) { this.numeroHistoriaClinica = numeroHistoriaClinica; }

    public String getDni() { return dni; }
    public void setDni(String dni) { this.dni = dni; }

    public String getNombres() { return nombres; }
    public void setNombres(String nombres) { this.nombres = nombres; }

    public String getApellidos() { return apellidos; }
    public void setApellidos(String apellidos) { this.apellidos = apellidos; }

    public LocalDate getFechaNacimiento() { return fechaNacimiento; }
    public void setFechaNacimiento(LocalDate fechaNacimiento) { this.fechaNacimiento = fechaNacimiento; }

    public String getSexo() { return sexo; }
    public void setSexo(String sexo) { this.sexo = sexo; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    public String getAlergias() { return alergias; }
    public void setAlergias(String alergias) { this.alergias = alergias; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public LocalDateTime getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(LocalDateTime fechaRegistro) { this.fechaRegistro = fechaRegistro; }

    // Este método se ejecuta automáticamente justo ANTES de guardar en la BD
    // Registra la fecha y hora actual del sistema
    @PrePersist
    protected void onCreate() {
        fechaRegistro = LocalDateTime.now();
    }
}
