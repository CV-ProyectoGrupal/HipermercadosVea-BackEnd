package com.plaza_vea.plaza.vea.geografia_tiendas.entidad;

/**
 * Modalidades de entrega, con el nombre exacto del enum de PostgreSQL
 * {@code modalidad_entrega}.
 *
 * <p>Las constantes van en minuscula a proposito: se mapean con
 * {@code @Enumerated(STRING)} + {@code @JdbcTypeCode(SqlTypes.NAMED_ENUM)}, y
 * PostgreSQL rechaza {@code "EXPRESS"} ({@code 22P02}) porque sus valores son
 * {@code express}, {@code programado} y {@code recojo}.
 */
public enum ModalidadEntrega {
    express,
    programado,
    recojo;

    /** Valor tal como vive en la base. */
    public String getValor() {
        return name();
    }

    public boolean esDelivery() {
        return this == express || this == programado;
    }
}
