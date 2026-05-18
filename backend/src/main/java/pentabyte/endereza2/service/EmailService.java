package pentabyte.endereza2.service;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import pentabyte.endereza2.entity.Reserva;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    // Spring inyecta automáticamente el MailSender usando las propiedades de Mailtrap
    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void notificarCancelacionTurno(List<Reserva> reservas) {
        if (reservas.isEmpty()) return;

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy 'a las' HH:mm 'hs'");

        // Iteramos sobre cada reserva para enviarle un mail personalizado a cada paciente
        for (Reserva reserva : reservas) {
            String emailCliente = reserva.getCliente().getPersona().getEmail(); 
            String nombreCliente = reserva.getCliente().getPersona().getNombre();
            String nombreActividad = reserva.getTurno().getActividad().getNombre();
            String fechaTurno = reserva.getTurno().getFechaHora().format(formatter);

            //verifico si tiene pagos para agregar el texto de reembolso
            String textoReembolso = "";
            if (reserva.getPagos() != null && !reserva.getPagos().isEmpty()) {
                textoReembolso = " Se te reembolsará el dinero que habías abonado.";
            }

            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom("no-reply@endereza2.com");
            message.setTo(emailCliente);
            message.setSubject("Cancelación de Turno - Endereza2");
            
            message.setText("Hola " + nombreCliente + ",\n\n" +
                    "Te informamos que debido a imprevistos en el centro kinesiológico, " +
                    "el turno que tenías reservado para '" + nombreActividad + "' el día " + fechaTurno + " ha sido cancelado.\n\n" +
                    "Por favor, ingresá a la aplicación para seleccionar un nuevo horario disponible. " + textoReembolso + " \n\n" +
                    "Disculpá las molestias ocasionadas.\n\n" +
                    "Saludos,\nEl equipo de Endereza2.");

            // Despachamos el correo hacia la bandeja de Mailtrap
            mailSender.send(message);
        }
    }
}