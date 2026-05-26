package pentabyte.endereza2.service;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import pentabyte.endereza2.entity.Reserva;
import pentabyte.endereza2.entity.Suscripcion;
import pentabyte.endereza2.repository.ListaEsperaRepository;
import pentabyte.endereza2.repository.ReservaRepository;
import pentabyte.endereza2.repository.SuscripcionRepository;
import pentabyte.endereza2.repository.ReembolsoRepository;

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
        System.out.println("🧹 [Escoba Automática] Pasando la escoba de registros pendientes...");

        // Definimos el tiempo de tolerancia: 15 minutos atrás
        LocalDateTime limiteTiempo = LocalDateTime.now().minusMinutes(15);

        // =================================================================
        // 1. LIMPIEZA DE PACKS (Y RESERVAS SUELTAS REBOTADAS)
        // =================================================================
        // Buscamos reservas pendientes que se crearon hace más de 15 minutos y siguen "fantasmas"
        // (Asegurate de que tu entidad Reserva tenga un campo fechaCreacion o usar la fechaHora del turno como aproximación)
        // Para este ejemplo, asumimos que filtrás por registros que el usuario abandonó:
        List<Reserva> reservasAbandonadas = reservaRepository.findByPendienteTrueAndFechaCreacionBefore(limiteTiempo);

        if (!reservasAbandonadas.isEmpty()) {
        	for (Reserva r : reservasAbandonadas) {
                reembolsoRepository.deleteByReservaId(r.getId()); 
            }
            reservaRepository.deleteAll(reservasAbandonadas);
            System.out.println("🗑️ Se eliminaron " + reservasAbandonadas.size() + " reservas/packs abandonados por falta de pago.");
        }

        // =================================================================
        // 2. LIMPIEZA DE SUSCRIPCIONES
        // =================================================================
        List<Suscripcion> suscripcionesAbandonadas = suscripcionRepository.findByPendienteTrueAndFechaInicioBefore(limiteTiempo);

        for (Suscripcion sub : suscripcionesAbandonadas) {
        	// Buscamos las reservas que cuelgan de esta suscripción antes de borrarlas en lote
            List<Reserva> reservasDeLaSuscripcion = reservaRepository.findBySuscripcionId(sub.getId());
            
            // 🚀 Blindaje: Borramos reembolsos fantasmas asociados a estas reservas
            for (Reserva r : reservasDeLaSuscripcion) {
                reembolsoRepository.deleteByReservaId(r.getId());
            }
        	
            // Borramos primero los hijos (Reservas y Listas de espera atadas a esta suscripción)
            reservaRepository.deleteBySuscripcionId(sub.getId());
            listaEsperaRepository.deleteBySuscripcionId(sub.getId());
            
            // Borramos al padre
            suscripcionRepository.delete(sub);
            System.out.println("🗑️ Suscripción ID " + sub.getId() + " y sus desgloses eliminados por falta de pago.");
        }
    }
}