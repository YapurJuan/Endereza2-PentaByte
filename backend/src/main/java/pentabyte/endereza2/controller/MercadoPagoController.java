package pentabyte.endereza2.controller;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.mercadopago.resources.payment.Payment;

import pentabyte.endereza2.dto.PagoResponseDTO;
import pentabyte.endereza2.entity.Reserva;
import pentabyte.endereza2.entity.Suscripcion;
import pentabyte.endereza2.enums.EstadoPago;
import pentabyte.endereza2.repository.PagoRepository;
import pentabyte.endereza2.repository.ReservaRepository;
import pentabyte.endereza2.repository.SuscripcionRepository;
import pentabyte.endereza2.service.MercadoPagoService;

@RestController
@RequestMapping("/api/pagos")
@CrossOrigin(origins = "http://localhost:4200") // Para que Angular no rebote por CORS
public class MercadoPagoController {
	private final MercadoPagoService mercadoPagoService;
    private final ReservaRepository reservaRepository; // Agregamos el repositorio de reservas
    private final SuscripcionRepository suscripcionRepository;
    private final PagoRepository pagoRepository;
    
    public MercadoPagoController(MercadoPagoService mercadoPagoService, ReservaRepository reservaRepository, SuscripcionRepository suscripcionRepository, PagoRepository pagoRepository) {
        this.mercadoPagoService = mercadoPagoService;
        this.reservaRepository = reservaRepository;
        this.suscripcionRepository = suscripcionRepository;
        this.pagoRepository = pagoRepository;
    }
    @PostMapping("/generar-link/{idReserva}")
    public ResponseEntity<?> generarLinkPagoReserva(@PathVariable Long idReserva) {

        Optional<Reserva> reservaOpt = reservaRepository.findById(idReserva);
        if (reservaOpt.isEmpty()) {
            return ResponseEntity.badRequest().body("Reserva no encontrada");
        }
        Reserva reserva = reservaOpt.get();
        
        // HILANDO FINO: Validaciones de borrado lógico
        if (reserva.getTurno() == null || !reserva.getTurno().getActivo()) {
            return ResponseEntity.badRequest().body("El turno asociado a esta reserva fue cancelado.");
        }
        if (!reserva.getTurno().getActividad().isActivo()) {
            return ResponseEntity.badRequest().body("La actividad de esta reserva ya no está disponible.");
        }
        
        // 👇 MISMA VALIDACIÓN: Si la reserva ya no es un "fantasma" pendiente
        /*if (!reserva.isPendiente()) {
            return ResponseEntity.badRequest().body("Esta reserva ya está confirmada y no requiere generar un nuevo link de pago.");
        }*/
        
        // Freno en seco si ya está pagada
        if (reserva.getEstadoPago() == EstadoPago.PAGO) {
            return ResponseEntity.badRequest().body("Esta reserva ya se encuentra abonada en su totalidad.");
        }
        
        BigDecimal montoACobrar = reserva.getMontoRestante(); 
        if (montoACobrar.compareTo(BigDecimal.ZERO) <= 0) {
            return ResponseEntity.badRequest().body("Esta reserva no tiene saldo pendiente a cobrar.");
        }

        String tituloCobro = "Reserva #" + reserva.getId() + " - " + reserva.getTurno().getActividad().getNombre();

        PagoResponseDTO respuesta = mercadoPagoService.crearPreferenciaPago(
                tituloCobro, 
                montoACobrar, 
                "RES-" + reserva.getId() 
        );

        return ResponseEntity.ok(respuesta);
    }
 // =========================================================================
    // ENDPOINT PARA GENERAR LINK DE PACK DE CLASES (Múltiples Reservas)
    // =========================================================================
    @PostMapping("/generar-link-pack")
    public ResponseEntity<?> generarLinkPagoPack(
            @RequestBody List<Long> idsReservas,
            @RequestParam(defaultValue = "false") boolean esSena) {

        List<Reserva> reservasPack = reservaRepository.findAllById(idsReservas);

        // HILANDO FINO: Filtramos las reservas que hayan sido dadas de baja 
        List<Reserva> reservasValidas = reservasPack.stream()
                .filter(r -> r.getTurno() != null && r.getTurno().getActivo())
                .filter(r -> r.getTurno().getActividad() != null && r.getTurno().getActividad().isActivo())
                .toList();

        if (reservasValidas.isEmpty()) {
            return ResponseEntity.badRequest().body("Las reservas indicadas fueron canceladas o los turnos ya no están disponibles.");
        }

        // 👇 NUEVA VALIDACIÓN: Freno si ABSOLUTAMENTE TODAS ya están pagadas
        boolean todasPagadas = reservasValidas.stream().allMatch(r -> r.getEstadoPago() == EstadoPago.PAGO);
        if (todasPagadas) {
            return ResponseEntity.badRequest().body("Todas las reservas de este pack ya se encuentran pagadas.");
        }

        // 1. Usamos la lista LIMPIA (reservasValidas) para sumar la plata
        // CORRECCIÓN: Cambiado a != PAGO para incluir tanto NO_PAGO como SENIADO
        BigDecimal costoTotal = reservasValidas.stream()
                .filter(r -> r.getEstadoPago() != EstadoPago.PAGO) 
                .map(Reserva::getMontoRestante) 
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (costoTotal.compareTo(BigDecimal.ZERO) <= 0) {
            return ResponseEntity.badRequest().body("Este pack ya no tiene saldo pendiente a cobrar.");
        }

        BigDecimal montoACobrar = costoTotal;
        String tituloCobro = "Pack de " + reservasValidas.size() + " clases";

        if (esSena) {
            montoACobrar = costoTotal.divide(new BigDecimal("2"), java.math.RoundingMode.HALF_UP);
            tituloCobro = "SEÑA - " + tituloCobro;
        }

        // 3. Mandamos a Mercado Pago SOLO los IDs de las reservas que NO están pagadas aún
        String refIds = reservasValidas.stream()
                .filter(r -> r.getEstadoPago() != EstadoPago.PAGO)
                .map(r -> String.valueOf(r.getId()))
                .collect(Collectors.joining("-"));

        PagoResponseDTO respuesta = mercadoPagoService.crearPreferenciaPago(
                tituloCobro, 
                montoACobrar, 
                "PACK-" + refIds 
        );

        return ResponseEntity.ok(respuesta);
    }
 // =========================================================================
    // ENDPOINT PARA GENERAR LINK DE LA SUSCRIPCIÓN MENSUAL
    // =========================================================================
    @PostMapping("/generar-link-suscripcion/{idSuscripcion}")
    public ResponseEntity<?> generarLinkPagoSuscripcion(
            @PathVariable Long idSuscripcion,
            @RequestParam(name = "sena", defaultValue = "false") boolean esSena) { 
            
        Suscripcion suscripcion = suscripcionRepository.findById(idSuscripcion).orElseThrow();
        
        // HILANDO FINO: Verificamos el borrado lógico general
        if (!suscripcion.isActivo() && !suscripcion.isPendiente()) {
            return ResponseEntity.badRequest().body("Esta suscripción fue dada de baja.");
        }


        // Freno en seco por estado de pago (por doble seguridad)
        if (suscripcion.getEstadoPago() == EstadoPago.PAGO) {
            return ResponseEntity.badRequest().body("Este abono mensual ya se encuentra pagado en su totalidad.");
        }

        BigDecimal montoACobrar = suscripcion.getMontoRestante();

        if (montoACobrar.compareTo(BigDecimal.ZERO) <= 0) {
            return ResponseEntity.badRequest().body("Esta suscripción no tiene saldo pendiente a cobrar.");
        }

        String tituloCobro = "Suscripción Mensual #" + suscripcion.getId() + " - " + suscripcion.getCliente().getPersona().getNombre();
        
        if (esSena) {
            montoACobrar = montoACobrar.divide(new BigDecimal("2"), java.math.RoundingMode.HALF_UP);
            tituloCobro = "SEÑA - " + tituloCobro;
        }

        PagoResponseDTO respuesta = mercadoPagoService.crearPreferenciaPago(
                tituloCobro, 
                montoACobrar, 
                "SUS-" + suscripcion.getId() 
        );
        
        return ResponseEntity.ok(respuesta);
    }
    @PostMapping("/webhook")
    public ResponseEntity<?> recibirNotificacionMercadoPago(@RequestBody Map<String, Object> notificacion) {
        try {
            String tipo = (String) notificacion.get("type");
            
            if ("payment".equals(tipo)) {
                Map<String, Object> data = (Map<String, Object>) notificacion.get("data");
                Long idPayment = Long.valueOf((String) data.get("id"));

                Payment pagoMP = mercadoPagoService.obtenerDetallePago(idPayment);

                if ("approved".equals(pagoMP.getStatus())) {
                    String referencia = pagoMP.getExternalReference();
                    
                    // ¡CLAVE! Traemos cuánta plata real entró en este pago
                    BigDecimal dineroIngresado = pagoMP.getTransactionAmount(); 
                    
                    if (referencia != null && referencia.startsWith("RES-")) {
                        // ==========================================
                        // 1. CASO RESERVA INDIVIDUAL (Suelto o Deuda)
                        // ==========================================
                        Long idReserva = Long.valueOf(referencia.split("-")[1]);
                        Reserva reserva = reservaRepository.findById(idReserva).orElseThrow();
                        
                        // Creamos el pago y se lo asignamos
                        pentabyte.endereza2.entity.Pago nuevoPago = new pentabyte.endereza2.entity.Pago();
                        nuevoPago.setMonto(dineroIngresado);
                        pagoRepository.save(nuevoPago); // Guardamos en BD primero
                        reserva.getPagos().add(nuevoPago);
                        
                        // Evaluamos si alcanzó para pagar todo o si quedó seña
                        if (reserva.getMontoRestante().compareTo(BigDecimal.ZERO) <= 0) {
                            reserva.setEstadoPago(EstadoPago.PAGO);
                        } else {
                            reserva.setEstadoPago(EstadoPago.SENIADO); 
                        }
                        
                        reservaRepository.save(reserva);
                        System.out.println("Reserva " + idReserva + " procesada. Quedó en: " + reserva.getEstadoPago());

                    } else if (referencia != null && referencia.startsWith("PACK-")) {
                    	// ==========================================
                    	// 2. CASO PACK (Múltiples clases)
                    	// ==========================================
                    	String[] partes = referencia.split("-");
                    	List<Long> idsReservas = new ArrayList<>();
                    	for (int i = 1; i < partes.length; i++) {
                    	    idsReservas.add(Long.valueOf(partes[i]));
                    	}

                    	List<Reserva> reservasPack = reservaRepository.findAllById(idsReservas);

                    	// Repartimos la plata (y asumimos que este método les setea el EstadoPago)
                    	aplicarDistribucionEquitativa(reservasPack, dineroIngresado);

                    	// 👇 EL BLINDAJE: Las pasamos a activas, no pendientes, y sacamos la cancelación 👇
                    	for (Reserva reserva : reservasPack) {
                    	    reserva.setPendiente(false);
                    	    reserva.setActivo(true); // Por si la escoba la llegó a tocar durante el pago
                    	}

                    	// Guardamos todas las modificaciones de un plumazo
                    	reservaRepository.saveAll(reservasPack);

                    	System.out.println("Pack cobrado. Plata distribuida y reservas activadas: " + idsReservas);

                    } else if (referencia != null && referencia.startsWith("SUS-")) {
                    	// ==========================================
                    	// 3. CASO SUSCRIPCIÓN (¡Refactorizado!)
                    	// ==========================================
                    	Long idSuscripcion = Long.valueOf(referencia.split("-")[1]);
                    	Suscripcion suscripcion = suscripcionRepository.findById(idSuscripcion).orElseThrow(() -> new RuntimeException("No hay una suscripcion con ese id"));

                    	// 1. Creamos el pago asociado directamente al padre
                    	pentabyte.endereza2.entity.Pago nuevoPago = new pentabyte.endereza2.entity.Pago();
                    	nuevoPago.setMonto(dineroIngresado);
                    	nuevoPago.setSuscripcion(suscripcion); // <-- Nueva relación
                    	pagoRepository.save(nuevoPago); 

                    	suscripcion.getPagos().add(nuevoPago);
                    	suscripcion.setPendiente(false);
                    	suscripcion.setActivo(true);

                    	// 2. Evaluamos el estado usando el saldo restante
                    	if (suscripcion.getMontoRestante().compareTo(BigDecimal.ZERO) <= 0) {
                    	    suscripcion.setEstadoPago(EstadoPago.PAGO);
                    	} else {
                    	    suscripcion.setEstadoPago(EstadoPago.SENIADO);
                    	}

                    	suscripcionRepository.save(suscripcion);

                    	// 👇 3. EL PASO CLAVE: Propagamos el estado a los hijos (Reservas) 👇
                    	List<Reserva> turnosHijos = reservaRepository.findBySuscripcionId(suscripcion.getId());

                    	for (Reserva turno : turnosHijos) {
                    	    // Le asignamos el MISMO estado que sacó el padre arriba (PAGO o SENIADO)
                    	    turno.setEstadoPago(suscripcion.getEstadoPago()); 
                    	    // Lo blindamos para asegurarnos de que no esté cancelado
                    	    turno.setActivo(true); 
                    	    turno.setPendiente(false);
                    	}

                    	// Guardamos todos los hijos actualizados de golpe en la base de datos
                    	reservaRepository.saveAll(turnosHijos);

                    	System.out.println("Suscripción " + idSuscripcion + " cobrada y turnos actualizados. Estado actual: " + suscripcion.getEstadoPago());
                    }
                }
            }
            return ResponseEntity.ok().build();

        } catch (Exception e) {
            System.err.println("Error procesando Webhook: " + e.getMessage());
            return ResponseEntity.ok().build();
        }
    }

    // =================================================================================
    // MÉTODO AUXILIAR: EL "EFECTO CASCADA" (Reparte el dinero hasta quedarse sin saldo)
    // =================================================================================
    private void aplicarEfectoCascada(List<Reserva> reservas, BigDecimal dineroDisponible) {
        for (Reserva reserva : reservas) {
            if (dineroDisponible.compareTo(BigDecimal.ZERO) <= 0) {
                break; // Se nos acabó el presupuesto que entró por Mercado Pago
            }
            
            BigDecimal deudaReserva = reserva.getMontoRestante();
            
            if (deudaReserva.compareTo(BigDecimal.ZERO) > 0) {
                // Pagamos la deuda entera, o lo que nos quede de saldo (lo que sea menor)
                BigDecimal aPagar = dineroDisponible.min(deudaReserva);
                
                pentabyte.endereza2.entity.Pago nuevoPago = new pentabyte.endereza2.entity.Pago();
                nuevoPago.setMonto(aPagar);
                pagoRepository.save(nuevoPago); // Asumimos que tenés este repositorio
                reserva.setPendiente(false);
                reserva.setActivo(true);
                reserva.getPagos().add(nuevoPago);
                dineroDisponible = dineroDisponible.subtract(aPagar); // Descontamos de la billetera virtual
                
                // Actualizamos el estado de esta reserva particular
                if (reserva.getMontoRestante().compareTo(BigDecimal.ZERO) <= 0) {
                    reserva.setEstadoPago(EstadoPago.PAGO);
                } else {
                    reserva.setEstadoPago(EstadoPago.SENIADO);
                }
            }
        }
        // Guardamos todo el lote de reservas actualizadas
        reservaRepository.saveAll(reservas);
    }
    private void aplicarDistribucionEquitativa(List<Reserva> reservas, BigDecimal dineroIngresado) {
        if (reservas.isEmpty() || dineroIngresado.compareTo(BigDecimal.ZERO) <= 0) {
            return; 
        }

        int cantidadClases = reservas.size();
        
        // 1. Calculamos cuánto le toca a cada clase (división exacta con 2 decimales hacia abajo)
        BigDecimal montoPorClase = dineroIngresado.divide(new BigDecimal(cantidadClases), 2, RoundingMode.DOWN);
        BigDecimal acumuladoRepartido = BigDecimal.ZERO;

        for (int i = 0; i < cantidadClases; i++) {
            Reserva reserva = reservas.get(i);
            
            // 2. A la última clase le asignamos el "resto" de la división para no perder ni un centavo
            BigDecimal aPagar;
            if (i == cantidadClases - 1) {
                aPagar = dineroIngresado.subtract(acumuladoRepartido);
            } else {
                aPagar = montoPorClase;
            }
            
            acumuladoRepartido = acumuladoRepartido.add(aPagar);

            if (aPagar.compareTo(BigDecimal.ZERO) > 0) {
                // 3. Creamos y guardamos el pago
                pentabyte.endereza2.entity.Pago nuevoPago = new pentabyte.endereza2.entity.Pago();
                nuevoPago.setMonto(aPagar);
                pagoRepository.save(nuevoPago); 
                
                reserva.getPagos().add(nuevoPago);
                
                // 4. Evaluamos el estado: ¿La plata asignada alcanzó para cubrir el 100% de esta clase?
                if (reserva.getMontoRestante().compareTo(BigDecimal.ZERO) <= 0) {
                    reserva.setEstadoPago(EstadoPago.PAGO);
                } else {
                    reserva.setEstadoPago(EstadoPago.SENIADO);
                }
            }
        }
    }
}
