package com.plaza_vea.plaza.vea.transversal.error;

import java.time.Instant;
import java.util.List;

/** Respuesta de error estandar del API. Siempre en espanol, siempre con codigo propio. */
public record ApiErrorResponse(
        String codigo,
        String mensaje,
        Instant timestamp,
        String detalle,
        List<CampoInvalido> camposInvalidos) {

    public record CampoInvalido(String campo, String mensaje) {
    }

    public static ApiErrorResponse of(ErrorCode code, Instant timestamp) {
        return new ApiErrorResponse(code.getCode(), code.getMessage(), timestamp, null, null);
    }

    public static ApiErrorResponse of(ErrorCode code, String mensaje, Instant timestamp) {
        return new ApiErrorResponse(code.getCode(), mensaje, timestamp, null, null);
    }

    public static ApiErrorResponse of(ErrorCode code, String mensaje, String detalle, Instant timestamp) {
        return new ApiErrorResponse(code.getCode(), mensaje, timestamp, detalle, null);
    }
}
