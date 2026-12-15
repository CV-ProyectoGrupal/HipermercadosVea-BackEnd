package com.plaza_vea.plaza.vea.cliente.dto;

import com.plaza_vea.plaza.vea.cliente.entidad.DatoFacturacion;

/** Dato de facturacion del cliente autenticado. */
public record DatoFacturacionDto(
        Long id,
        String ruc,
        String razonSocial,
        String direccionFiscal,
        boolean esPredeterminado) {

    public static DatoFacturacionDto de(DatoFacturacion dato) {
        return new DatoFacturacionDto(
                dato.getId(),
                dato.getRuc() == null ? null : dato.getRuc().trim(),
                dato.getRazonSocial(),
                dato.getDireccionFiscal(),
                dato.isEsPredeterminado());
    }
}
