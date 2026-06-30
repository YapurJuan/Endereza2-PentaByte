package pentabyte.endereza2.service;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import pentabyte.endereza2.entity.Cliente;
import pentabyte.endereza2.entity.Persona;
import pentabyte.endereza2.entity.Reserva;
import pentabyte.endereza2.entity.Suscripcion;
import pentabyte.endereza2.entity.Turno;
import pentabyte.endereza2.enums.EstadoPago;
import pentabyte.endereza2.repository.PersonaRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class EmailService {

    private final JavaMailSender mailSender;
    private final PersonaRepository personaRepository;

    // Spring inyecta automáticamente el MailSender usando las propiedades de Mailtrap
    public EmailService(JavaMailSender mailSender, PersonaRepository personaRepository) {
        this.mailSender = mailSender;
        this.personaRepository = personaRepository;
    }

    public void notificarEliminacionTurno(Reserva reserva) {

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy 'a las' HH:mm 'hs'");
        
        String emailCliente = reserva.getCliente().getPersona().getEmail(); 
        String nombreCliente = reserva.getCliente().getPersona().getNombre();
        String nombreActividad = reserva.getTurno().getActividad().getNombre();
        String fechaTurno = reserva.getTurno().getFechaHora().format(formatter);

        // Verificamos el estado de pago general. 
        // Si está PAGO o SEÑADO, informamos que habrá una devolución.
        String textoReembolso = "";
        if (reserva.getEstadoPago() != null && reserva.getEstadoPago() != EstadoPago.NO_PAGO) {
            textoReembolso = " Se te reintegrará el pago o crédito correspondiente.";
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
    
    public void notificarModificacionTurno(boolean cambioEncargado, boolean cambioSala, boolean cambioFechaHora,
    										Reserva reserva, Turno turnoModificado) {
    	if(cambioEncargado || cambioSala || cambioFechaHora) {
	    	DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy 'a las' HH:mm 'hs'");
	        
	        String emailCliente = reserva.getCliente().getPersona().getEmail(); 
	        String nombreCliente = reserva.getCliente().getPersona().getNombre();
	        String nombreActividad = reserva.getTurno().getActividad().getNombre();
	        String fechaTurno = reserva.getTurno().getFechaHora().format(formatter);
	        
	        SimpleMailMessage message = new SimpleMailMessage();
	        message.setFrom("no-reply@endereza2.com");
	        message.setTo(emailCliente);
	        message.setSubject("Modificación de Turno - Endereza2");
	        
	        StringBuilder textoModificacion = new StringBuilder();
	        if(cambioEncargado) {
	        	textoModificacion.append(" • ").append("El ecargado del turno será el profesional " + 
	        											turnoModificado.getEncargado().getNombre() + " " +
	        											turnoModificado.getEncargado().getApellido() + "\n");
	        }
	        if(cambioSala) {
	        	textoModificacion.append(" • ").append("La actividad se realizará en la sala " + 
						turnoModificado.getSala().getNombre() + "\n");
	        }
	        if(cambioFechaHora) {
	        	textoModificacion.append(" • ").append("La actividad se realizará el día " + 
						turnoModificado.getFechaHora().format(formatter) + "\n");
	        }
	        
	        message.setText("Hola " + nombreCliente + ",\n\n" +
	                "Te informamos que debido a imprevistos en el centro kinesiológico, " +
	                "el turno que tenías reservado para '" + nombreActividad + "' el día " + fechaTurno + " ha sufrido " +
	                "las siguientes modificaciones: \n" + 
	                textoModificacion + " \n\n" +
	                "Disculpá las molestias ocasionadas.\n\n" +
	                "Saludos,\nEl equipo de Endereza2.");
	
	        // Despachamos el correo hacia la bandeja de Mailtrap
	        mailSender.send(message);
    	}
    }
    
    public void notificarListaEspera(Cliente cliente, Turno turno) {
    	DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy 'a las' HH:mm 'hs'");
    	
    	String emailCliente = cliente.getPersona().getEmail(); 
        String nombreCliente = cliente.getPersona().getNombre();
        String nombreActividad = turno.getActividad().getNombre();
        String fechaTurno = turno.getFechaHora().format(formatter);
    	
    	SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom("no-reply@endereza2.com");
        message.setTo(emailCliente);
        message.setSubject("Asignación de Turno - Endereza2");
        
        message.setText("Hola " + nombreCliente + ",\n\n" +
                "Te informamos que, por estar anotado en la lista de espera, " +
                "se te asignó un turno para la actividad '" + nombreActividad + "' el día " + fechaTurno + "\n\n" +
                "Por favor, ingresá a la aplicación o acercate al centro kinesiologico para efectuar el pago. \n\n" +
                "Gracias por tu atención.\n\n" +
                "Saludos,\nEl equipo de Endereza2.");

        // Despachamos el correo hacia la bandeja de Mailtrap
        mailSender.send(message);
    }
    
    public void notificarReembolsoDineroReserva(Reserva reserva) {
    	DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy 'a las' HH:mm 'hs'");
    	
    	String nombreYApellidoCliente = reserva.getCliente().getPersona().getNombre() + " " + reserva.getCliente().getPersona().getApellido();
    	String dniCliente = reserva.getCliente().getPersona().getDni();
    	String nombreActividad = reserva.getTurno().getActividad().getNombre();
        String fechaTurno = reserva.getTurno().getFechaHora().format(formatter);
        BigDecimal costo = reserva.getCosto();
        
        List<Persona> administradores = this.personaRepository.findByRoles_Nombre("ROL_ADMIN");
        
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom("no-reply@endereza2.com");
        message.setSubject("Solicitud de Reembolso - Endereza2");
        
        for (Persona admin : administradores) {
        	message.setTo(admin.getEmail());
        	message.setText("Hola " + admin.getNombre() + ",\n\n" +
                    "Te informamos que el cliente " + nombreYApellidoCliente + " ,DNI: " + dniCliente + 
                    " ha solicitado un reembolso por su cancelación de un turno para la actividad '" + 
                    nombreActividad + "' el día " + fechaTurno + ".\n\n" +
                    "El total a reembolsar es de $ " + costo + ". \n\n" +
                    "Gracias por tu atención.\n\n" +
                    "Saludos,\nEl equipo de Endereza2.");

            // Despachamos el correo hacia la bandeja de Mailtrap
            mailSender.send(message);
        }
    }
    
    public void notificarReembolsoDineroSuscripcion(Suscripcion suscripcion, boolean pagoCompleto) {
    	DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy 'a las' HH:mm 'hs'");
    	
    	String nombreYApellidoCliente = suscripcion.getCliente().getPersona().getNombre() + " " + suscripcion.getCliente().getPersona().getApellido();
    	String dniCliente = suscripcion.getCliente().getPersona().getDni();
    	String nombreActividad = suscripcion.getTurno().getActividad().getNombre();
        String fechaTurno = suscripcion.getTurno().getFechaHora().format(formatter);
        BigDecimal divisor = new BigDecimal("2");
        BigDecimal costo = pagoCompleto ? suscripcion.getCosto() : (suscripcion.getCosto().divide(divisor,2,RoundingMode.HALF_UP));
        
        List<Persona> administradores = this.personaRepository.findByRoles_Nombre("ROL_ADMIN");
        
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom("no-reply@endereza2.com");
        message.setSubject("Solicitud de Reembolso - Endereza2");
        
        for (Persona admin : administradores) {
        	message.setTo(admin.getEmail());
        	message.setText("Hola " + admin.getNombre() + ",\n\n" +
                    "Te informamos que el cliente " + nombreYApellidoCliente + " ,DNI: " + dniCliente + 
                    " ha solicitado un reembolso por su cancelación de una suscripcion para la actividad '" + 
                    nombreActividad + "' el día " + fechaTurno + ".\n\n" +
                    "El total a reembolsar es de $ " + costo + ". \n\n" +
                    "Gracias por tu atención.\n\n" +
                    "Saludos,\nEl equipo de Endereza2.");

            // Despachamos el correo hacia la bandeja de Mailtrap
            mailSender.send(message);
        }
    }
    
    
    public void enviarLinkRecuperacion(Persona persona, String token) {
    	
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom("no-reply@endereza2.com");
        message.setSubject("Solicitud de Recuperación de Contraseña - Endereza2");
        
        
    	message.setTo(persona.getEmail());
    	message.setText("Hola " + persona.getNombre() + ",\n\n" +
                "Recibimos una solicitud para restablecer la contraseña de tu cuenta en el sistema de Endereza2 (Centro de Kinesiología).\n\n" + 
                "Para elegir tu nueva clave de acceso, ingresá al siguiente enlace:\n\n" +
                "http://localhost:4200/recuperar-password?token=" + token + " \n\n" +
                "Este enlace es de un solo uso y expirará pronto por razones de seguridad. Si no solicitaste este blanqueo, ignorá este mensaje y tu clave actual se mantendrá sin cambios.\n\n" +
                "Saludos,\nEl equipo de Endereza2.");

        // Despachamos el correo hacia la bandeja de Mailtrap
        mailSender.send(message);
    }

    // enviar clave aleatoria al secretario
    public void enviarCredencialesSecretario(Persona persona, String passwordPlano) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom("no-reply@endereza2.com");
        message.setSubject("¡Bienvenido al equipo de Endereza2! - Credenciales de Acceso");

        message.setTo(persona.getEmail());
        message.setText("Hola " + persona.getNombre() + ",\n\n"
                + "Se te ha creado una cuenta de Secretario en el sistema de Endereza2 (Centro de Kinesiología).\n"
                + "Tus credenciales de acceso para el panel administrativo son:\n\n"
                + "DNI: " + persona.getDni() + "\n"
                + "Contraseña Temporal: " + passwordPlano + "\n\n"
                + "Por favor, ingresá al sistema mediante tu DNI y cambiá esta clave a la brevedad desde tu perfil por motivos de seguridad.\n\n"
                + "Gracias por sumarte al equipo.\n\n"
                + "Saludos,\nEl equipo de Endereza2.");

        // Despachamos el correo hacia la bandeja de Mailtrap
        mailSender.send(message);
    }
}