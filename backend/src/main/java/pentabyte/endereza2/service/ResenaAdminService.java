package pentabyte.endereza2.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import pentabyte.endereza2.dto.ComentarioDTO;
import pentabyte.endereza2.dto.DetalleValoracionDTO;
import pentabyte.endereza2.dto.ResumenActividadDTO;
import pentabyte.endereza2.entity.Reseña;
import pentabyte.endereza2.repository.ReseñaRepository;

@Service
@RequiredArgsConstructor
public class ResenaAdminService {

    private final ReseñaRepository reseñaRepository;

    // 1. VISTA GENERAL (Tarjetas de actividades)
    @Transactional(readOnly = true)
    public List<ResumenActividadDTO> obtenerResumenGeneral() {
        List<ResumenActividadDTO> resumen = reseñaRepository.obtenerResumenPorActividad();
        
        // Redondeamos el promedio a 1 decimal (ej: 4.5) para que se vea prolijo
        for (ResumenActividadDTO r : resumen) {
            if (r.getPromedio() != null) {
                BigDecimal bd = new BigDecimal(r.getPromedio()).setScale(1, RoundingMode.HALF_UP);
                r.setPromedio(bd.doubleValue());
            } else {
                r.setPromedio(0.0);
            }
        }
        return resumen;
    }

    // 2. VISTA DETALLE (Estilo Play Store)
    @Transactional(readOnly = true)
    public DetalleValoracionDTO obtenerDetallePorActividad(Long actividadId) {
        DetalleValoracionDTO detalle = new DetalleValoracionDTO();

        // A. Inicializamos el mapa de estrellas del 1 al 5 en cero
        Map<Integer, Long> distribucion = new HashMap<>();
        for (int i = 1; i <= 5; i++) {
            distribucion.put(i, 0L);
        }

        // B. Llenamos el mapa con los datos reales de la BD
        List<Object[]> resultadosBD = reseñaRepository.contarDistribucionEstrellas(actividadId);
        long totalResenas = 0;
        double sumaTotalEstrellas = 0;

        for (Object[] fila : resultadosBD) {
            Integer estrellas = (Integer) fila[0];
            Long cantidad = (Long) fila[1];
            
            distribucion.put(estrellas, cantidad);
            totalResenas += cantidad;
            sumaTotalEstrellas += (estrellas * cantidad);
        }

        detalle.setDistribucionEstrellas(distribucion);
        detalle.setTotalResenas(totalResenas);

        // C. Calculamos el promedio general en base a la distribución
        if (totalResenas > 0) {
            double promedio = sumaTotalEstrellas / totalResenas;
            BigDecimal bd = new BigDecimal(promedio).setScale(1, RoundingMode.HALF_UP);
            detalle.setPromedioGeneral(bd.doubleValue());
        } else {
            detalle.setPromedioGeneral(0.0);
        }

        // D. Traemos los comentarios escritos y los mapeamos al DTO
        List<Reseña> comentariosBD = reseñaRepository.buscarComentariosValidosPorActividad(actividadId);
        List<ComentarioDTO> comentariosDTO = comentariosBD.stream().map(r -> {
            ComentarioDTO dto = new ComentarioDTO();
            
            // 1. Ahora accedemos al cliente directamente desde la Reseña (porque no usás Reserva)
            if (r.getCliente() != null && r.getCliente().getPersona() != null) {
                dto.setClienteNombre(r.getCliente().getPersona().getNombre() + " " + 
                                     r.getCliente().getPersona().getApellido());
            } else {
                dto.setClienteNombre("Usuario Anónimo");
            }
            
            // 2. Como no tenés fecha de creación, podemos usar la fecha del turno como parche temporal
            // Si después le agregás el LocalDateTime fechaCreacion a tu entidad, cambiás esto a r.getFechaCreacion()
            if (r.getTurno() != null) {
                dto.setFecha(r.getTurno().getFechaHora()); 
            }
            
            // 3. Acá solucionamos lo del Enum. 
            // Tu Enum "Valoracion" probablemente tiene valores tipo UNA_ESTRELLA, DOS_ESTRELLAS, etc.
            // Al usar .ordinal(), Java lo convierte a un número entero (0, 1, 2, 3...). 
            // Podés sumarle 1 si tu Enum empieza de 0 pero querés que sea de 1 a 5.
            if (r.getValoracion() != null) {
                dto.setValoracion(r.getValoracion().ordinal() + 1); // Extraemos el número del Enum
            } else {
                dto.setValoracion(0);
            }
            
            dto.setDescripcion(r.getDescripcion());
            return dto;
        }).collect(Collectors.toList());

        detalle.setComentarios(comentariosDTO);

        return detalle;
    }
}