package com.plaza_vea.plaza.vea.cliente.entidad;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.ColumnTransformer;

/**
 * Cliente de la tienda. Se vincula con el usuario de Supabase por
 * {@code auth_user_id}; si no existe para ese usuario, se crea con el correo
 * del token.
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "cliente")
public class Cliente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Sub (uuid) del JWT de Supabase. Unico; null si no tiene usuario. */
    @Column(name = "auth_user_id")
    private java.util.UUID authUserId;

    /** citext en la base: no distingue mayusculas. Unico. */
    @Column(nullable = false, unique = true)
    private String email;

    private String nombres;

    private String apellidos;

    /** dni | ce | pasaporte | ruc */
    @Column(name = "tipo_documento")
    @ColumnTransformer(write = "?::tipo_documento")
    private String tipoDocumento;

    @Column(name = "numero_documento")
    private String numeroDocumento;

    private String telefono;

    @Column(name = "fecha_nacimiento")
    private java.time.LocalDate fechaNacimiento;

    @Column(nullable = false)
    private boolean activo = true;

    @Column(name = "creado_en", nullable = false)
    private Instant creadoEn = Instant.now();

    public String nombreCompleto() {
        String n = nombres == null ? "" : nombres.trim();
        String a = apellidos == null ? "" : apellidos.trim();
        String completo = (n + " " + a).trim();
        return completo.isEmpty() ? null : completo;
    }
}
