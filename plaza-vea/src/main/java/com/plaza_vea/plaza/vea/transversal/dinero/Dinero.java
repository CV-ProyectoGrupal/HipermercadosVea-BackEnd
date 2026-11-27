package com.plaza_vea.plaza.vea.transversal.dinero;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Manejo de dinero. Solo {@link BigDecimal} con 2 decimales y redondeo HALF_UP.
 *
 * <p>Nunca se usa double: el dinero aqui es exacto y se redondea en cada paso,
 * nunca al final sobre un acumulado.
 */
public final class Dinero {

    public static final int ESCALA = 2;
    public static final RoundingMode REDONDEO = RoundingMode.HALF_UP;

    private Dinero() {
    }

    /** Redondea a 2 decimales con HALF_UP. */
    public static BigDecimal redondear(BigDecimal valor) {
        return valor.setScale(ESCALA, REDONDEO);
    }

    /** Redondea a 2 decimales; null se trata como cero. */
    public static BigDecimal redondearOtroCero(BigDecimal valor) {
        return valor == null ? cero() : redondear(valor);
    }

    public static BigDecimal cero() {
        return BigDecimal.ZERO.setScale(ESCALA, REDONDEO);
    }

    /** Suma redondeando el resultado. */
    public static BigDecimal sumar(BigDecimal a, BigDecimal b) {
        return redondear(nuloACero(a).add(nuloACero(b)));
    }

    /** Resta redondeando el resultado. */
    public static BigDecimal restar(BigDecimal a, BigDecimal b) {
        return redondear(nuloACero(a).subtract(nuloACero(b)));
    }

    /** Multiplica por una cantidad entera y redondea. */
    public static BigDecimal multiplicar(BigDecimal unitario, int cantidad) {
        return redondear(nuloACero(unitario).multiply(BigDecimal.valueOf(cantidad)));
    }

    /** Aplica un porcentaje (por ejemplo 10.50 para 10,50%) y redondea. */
    public static BigDecimal porcentaje(BigDecimal base, BigDecimal porcentaje) {
        return redondear(nuloACero(base).multiply(nuloACero(porcentaje))
                .divide(new BigDecimal("100"), ESCALA + 4, REDONDEO));
    }

    public static BigDecimal nuloACero(BigDecimal valor) {
        return valor == null ? BigDecimal.ZERO : valor;
    }

    /** Cero o mas; lanza si el valor viene negativo (protege reglas de negocio). */
    public static void exigirNoNegativo(BigDecimal valor, String que) {
        if (nuloACero(valor).signum() < 0) {
            throw new IllegalArgumentException(que + " no puede ser negativo: " + valor);
        }
    }
}
