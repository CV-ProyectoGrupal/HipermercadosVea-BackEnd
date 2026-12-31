package com.plaza_vea.plaza.vea.transversal.error;

/**
 * Codigos de error de negocio. Cada uno tiene mensaje en espanol y un codigo HTTP.
 *
 * <p>Los codigos son propios del API y estables: los consumidores deben razonar por
 * codigo, no por el texto del mensaje.
 */
public enum ErrorCode {

    // --- Geografia y disponibilidad ---
    ZONA_NO_ENCONTRADO("ZONA_NO_ENCONTRADO", "La zona indicada no existe", 404),
    SIN_COBERTURA_ZONA("SIN_COBERTURA_ZONA",
            "Sin cobertura para esa zona: no hay tienda que atienda ese negocio, distrito y modalidad", 404),
    MODALIDAD_NO_DISPONIBLE_SKU("MODALIDAD_NO_DISPONIBLE_SKU",
            "Modalidad no disponible para el SKU: hay cobertura pero el producto la tiene bloqueada", 409),
    SLOT_NO_ENCONTRADO("SLOT_NO_ENCONTRADO", "El slot de entrega indicado no existe", 404),
    SLOT_SIN_CUPO("SLOT_SIN_CUPO", "Slot sin cupo disponible", 409),

    // --- Catalogo ---
    PRODUCTO_NO_ENCONTRADO("PRODUCTO_NO_ENCONTRADO", "El producto indicado no existe", 404),
    SKU_NO_ENCONTRADO("SKU_NO_ENCONTRADO", "El SKU indicado no existe", 404),
    SKU_INACTIVO("SKU_INACTIVO", "El SKU indicado no esta activo", 409),

    // --- Carrito ---
    CARRITO_NO_ENCONTRADO("CARRITO_NO_ENCONTRADO", "Carrito inexistente o no disponible", 404),
    CARRITO_VACIO("CARRITO_VACIO", "El carrito esta vacio", 409),
    CARRITO_YA_CONVERTIDO("CARRITO_YA_CONVERTIDO", "El carrito ya fue convertido en pedido", 409),
    LINEA_NO_ENCONTRADA("LINEA_NO_ENCONTRADA", "La linea indicada no existe en el carrito", 404),

    // --- Stock ---
    STOCK_INSUFICIENTE("STOCK_INSUFICIENTE", "Stock insuficiente en la tienda", 409),

    // --- Descuentos ---
    LIMITE_EXPRESS_EXCEDIDO("LIMITE_EXPRESS_EXCEDIDO",
            "Limite Express excedido: se supera el maximo de unidades permitido", 409),
    CUPON_INVALIDO("CUPON_INVALIDO", "Cupon invalido", 409),
    CUPON_NO_ENCONTRADO("CUPON_NO_ENCONTRADO", "El cupon indicado no existe", 404),

    // --- Envio ---
    SIN_TARIFA_ENVIO("SIN_TARIFA_ENVIO", "Sin tarifa de envio para esa combinacion", 409),

    // --- Pedido ---
    PEDIDO_NO_ENCONTRADO("PEDIDO_NO_ENCONTRADO", "Pedido inexistente", 404),
    PEDIDO_ESTADO_INVALIDO("PEDIDO_ESTADO_INVALIDO",
            "Pedido en estado invalido para realizar esta operacion", 409),
    TRANSICION_NO_PERMITIDA("TRANSICION_NO_PERMITIDA",
            "La transición de estado solicitada no está permitida", 409),
    CONFLICTO_CONCURRENCIA("CONFLICTO_CONCURRENCIA",
            "El recurso cambió durante la operación, reintenta", 409),
    DIRECCION_REQUERIDA("DIRECCION_REQUERIDA",
            "La modalidad delivery requiere una direccion guardada del cliente", 400),
    PUNTO_RECOJO_REQUERIDO("PUNTO_RECOJO_REQUERIDO",
            "La modalidad recojo requiere un punto de recojo", 400),
    SLOT_REQUERIDO("SLOT_REQUERIDO",
            "La modalidad programada o recojo requiere elegir un slot de entrega", 400),
    CLIENTE_REQUERIDO("CLIENTE_REQUERIDO", "Se requiere un cliente identificado", 401),

    // --- Seguridad ---
    NO_AUTENTICADO("NO_AUTENTICADO", "Se requiere autenticacion", 401),
    TOKEN_INVALIDO("TOKEN_INVALIDO", "Token invalido o expirado", 401),
    ACCESO_DENEGADO("ACCESO_DENEGADO", "No tiene permiso sobre este recurso", 403),

    // --- Generales ---
    VALIDACION("VALIDACION", "Los datos enviados no son validos", 400),
    RECURSO_NO_ENCONTRADO("RECURSO_NO_ENCONTRADO", "Recurso no encontrado", 404),
    CONFLICTO("CONFLICTO", "Conflicto con el estado actual del recurso", 409),
    ERROR_INTERNO("ERROR_INTERNO", "Error interno del servidor", 500);

    private final String code;
    private final String message;
    private final int httpStatus;

    ErrorCode(String code, String message, int httpStatus) {
        this.code = code;
        this.message = message;
        this.httpStatus = httpStatus;
    }

    public String getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }

    public int getHttpStatus() {
        return httpStatus;
    }
}
