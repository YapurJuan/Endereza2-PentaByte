package pentabyte.endereza2.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import pentabyte.endereza2.repository.PagoRepository;
import pentabyte.endereza2.repository.ClienteRepository;
import pentabyte.endereza2.repository.ReservaRepository;
import pentabyte.endereza2.entity.Pago;
import pentabyte.endereza2.entity.Reserva;
import pentabyte.endereza2.enums.EstadoPago;
import java.time.LocalDateTime;
import java.time.ZoneId;

@Service
public class PagoService {
    
    @Autowired
    private PagoRepository pagoRepository; // 👈 Corregido el tipeo
    @Autowired
    private ClienteRepository clienteRepository; // 👈 Corregido el tipeo
    @Autowired
    private ReservaRepository reservaRepository;

    public void registrarPago(Long idReserva) throws Exception {
        // 1. Extraemos la reserva manejando el Optional
        Reserva reserva = reservaRepository.findById(idReserva)
                .orElseThrow(() -> new Exception("No se encontró la reserva con ID: " + idReserva));

        // 2. Creamos y configuramos el pago
        Pago pago = new Pago();
        pago.setCliente(reserva.getCliente()); // 👈 Con paréntesis
        pago.setMonto(reserva.getCosto());
        
        // Le seteamos la hora local de Argentina al momento del pago
        pago.setFechaHora(LocalDateTime.now(ZoneId.of("America/Argentina/Buenos_Aires")));

        // 3. LA REGLA DE ORO DE JPA PARA RELACIONES BIDIRECCIONALES
        // Primero guardamos el pago para que MariaDB le genere un ID
        pagoRepository.save(pago);
        
        // Ahora, como Reserva es la DUEÑA de la relación, agregamos el pago a su lista
        reserva.getPagos().add(pago); // (Asegurate de que en Reserva.java tengas un atributo Set/List de pagos)
        
        reserva.setEstadoPago(EstadoPago.PAGO);        // Finalmente actualizamos la reserva para que se guarde el enlace en la base de datos
        reservaRepository.save(reserva);
    }
}
