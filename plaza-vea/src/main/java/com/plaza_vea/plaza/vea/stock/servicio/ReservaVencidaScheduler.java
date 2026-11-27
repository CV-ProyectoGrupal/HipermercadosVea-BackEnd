package com.plaza_vea.plaza.vea.stock.servicio;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Libera las reservas de stock activas vencidas.
 *
 * <p>Cada ejecucion devuelve el stock, marca la reserva como vencida y registra
 * el movimiento. Se puede desactivar con {@code app.reservas.scheduler-enabled=false}
 * (util en perfiles de prueba para no interferir con los datos de ejemplo).
 */
@Component
public class ReservaVencidaScheduler {

    private static final Logger log = LoggerFactory.getLogger(ReservaVencidaScheduler.class);

    private final StockService stockService;
    private final boolean habilitado;

    public ReservaVencidaScheduler(StockService stockService,
                                   @Value("${app.reservas.scheduler-enabled:true}") boolean habilitado) {
        this.stockService = stockService;
        this.habilitado = habilitado;
    }

    /** Cada minuto: la ventana de reserva es corta, no hace falta mas frecuencia. */
    @Scheduled(fixedDelayString = "${app.reservas.scheduler-delay-ms:60000}",
            initialDelayString = "${app.reservas.scheduler-initial-delay-ms:30000}")
    public void liberarVencidas() {
        if (!habilitado) {
            return;
        }
        try {
            int liberadas = stockService.liberarVencidas();
            if (liberadas > 0) {
                log.info("Reservas de stock vencidas liberadas: {}", liberadas);
            }
        } catch (Exception e) {
            // Nunca deja morir al scheduler por un fallo puntual.
            log.error("Error al liberar reservas vencidas", e);
        }
    }
}
