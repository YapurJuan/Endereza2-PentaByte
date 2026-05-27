package pentabyte.endereza2.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import pentabyte.endereza2.entity.Reserva;
import pentabyte.endereza2.entity.Suscripcion;
import pentabyte.endereza2.enums.EstadoPago;
import pentabyte.endereza2.repository.ListaEsperaRepository;
import pentabyte.endereza2.repository.ReembolsoRepository;
import pentabyte.endereza2.repository.ReservaRepository;
import pentabyte.endereza2.repository.SuscripcionRepository;

@Service
public class LimpiezaContratosService {

    private final ReservaRepository reservaRepository;
    private final SuscripcionRepository suscripcionRepository;
    private final ListaEsperaRepository listaEsperaRepository;
    private final ReembolsoRepository reembolsoRepository;
    

    public LimpiezaContratosService(ReservaRepository reservaRepository, 
                                    SuscripcionRepository suscripcionRepository,
                                    ListaEsperaRepository listaEsperaRepository,
                                    ReembolsoRepository reembolsoRepository) {
        this.reservaRepository = reservaRepository;
        this.suscripcionRepository = suscripcionRepository;
        this.listaEsperaRepository = listaEsperaRepository;
        this.reembolsoRepository = reembolsoRepository;
    }

    // El reloj corre cada 5 minutos (300.000 milisegundos)
    @Scheduled(fixedRate = 300000)
    @Transactional
    public void limpiarCarritosAbandonados() {
        System.out.println("🧹 [Escoba Automática] Pasando la escoba de carritos pendientes (fantasmas)...");

        // Definimos el tiempo de tolerancia: 15 minutos atrás
        LocalDateTime limite = LocalDateTime.now().minusMinutes(15);

        // =================================================================
        // 1. LIMPIEZA DE PACKS (Y RESERVAS SUELTAS) - SOLO FANTASMAS
        // =================================================================
        // Buscamos estrictamente las que tienen pendiente = true.
        // Si está en NO_PAGO pero pendiente = false, se salva y queda en el historial.
        List<Reserva> reservasFantasmas = reservaRepository.findByPendienteTrueAndFechaCreacionBefore(limite);

        if (!reservasFantasmas.isEmpty()) {
            for (Reserva r : reservasFantasmas) {
                reembolsoRepository.deleteByReservaId(r.getId()); 
            }
            reservaRepository.deleteAll(reservasFantasmas);
            System.out.println("🗑️ Se eliminaron " + reservasFantasmas.size() + " reservas fantasma (carrito abandonado).");
        }

        // =================================================================
        // 2. LIMPIEZA DE SUSCRIPCIONES - SOLO FANTASMAS
        // =================================================================
        // Buscamos estrictamente las suscripciones con pendiente = true.
        // (Asegurate de usar la fecha en que se generó la intención de pago, ej: fechaCreacion)
        List<Suscripcion> suscripcionesFantasmas = suscripcionRepository.findByPendienteTrueAndFechaInicioBefore(limite);

        for (Suscripcion sub : suscripcionesFantasmas) {
            List<Reserva> reservasDeLaSuscripcion = reservaRepository.findBySuscripcionId(sub.getId());
            
            for (Reserva r : reservasDeLaSuscripcion) {
                reembolsoRepository.deleteByReservaId(r.getId());
            }
            
            reservaRepository.deleteBySuscripcionId(sub.getId());
            listaEsperaRepository.deleteBySuscripcionId(sub.getId());
            
            suscripcionRepository.delete(sub);
            System.out.println("🗑️ Suscripción fantasma ID " + sub.getId() + " y sus desgloses eliminados.");
        }
    }
}