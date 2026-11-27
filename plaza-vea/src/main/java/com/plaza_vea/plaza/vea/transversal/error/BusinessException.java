package com.plaza_vea.plaza.vea.transversal.error;

/**
 * Excepcion de negocio. El servicio la lanza; el manejador global la traduce a HTTP.
 *
 * <p>Usar siempre que la regla de negocio se rompe de forma esperada (stock, cupon,
 * cobertura...). Nunca para errores de programacion: esas se dejan propagar.
 */
public class BusinessException extends RuntimeException {

    private final ErrorCode errorCode;
    private final transient Object[] args;

    public BusinessException(ErrorCode errorCode) {
        this(errorCode, new Object[0]);
    }

    public BusinessException(ErrorCode errorCode, String detail) {
        this(errorCode, new Object[] {detail});
    }

    private BusinessException(ErrorCode errorCode, Object[] args) {
        super(buildMessage(errorCode, args));
        this.errorCode = errorCode;
        this.args = args;
    }

    public ErrorCode getErrorCode() {
        return errorCode;
    }

    /** Detalle adicional (por ejemplo el codigo del cupon o del SKU). */
    public String getDetail() {
        return args.length > 0 && args[0] != null ? String.valueOf(args[0]) : null;
    }

    private static String buildMessage(ErrorCode code, Object[] args) {
        if (args.length > 0 && args[0] != null) {
            return code.getMessage() + ": " + args[0];
        }
        return code.getMessage();
    }
}
