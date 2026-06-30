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
import pentabyte.endereza2.dto.ResumenTurnoDTO;
import pentabyte.endereza2.entity.Reseña;
import pentabyte.endereza2.enums.Valoracion;
import pentabyte.endereza2.repository.ReseñaRepository;

@Service
@RequiredArgsConstructor
public class ResenaAdminService {

    private final ReseñaRepository reseñaRepository;

    // 1. VISTA GENERAL (Tarjetas de actividades)
    @Transactional(readOnly = true)
    public List<ResumenTurnoDTO> obtenerResumenGeneral() {
        List<ResumenTurnoDTO> resumen = reseñaRepository.obtenerResumenPorTurno();
        
        for (ResumenTurnoDTO r : resumen) {
            if (r.getPromedio() != null) {
            	double promedioAjustado = r.getPromedio() + 1.0;
                BigDecimal bd = new BigDecimal(promedioAjustado).setScale(1, RoundingMode.HALF_UP);
                r.setPromedio(bd.doubleValue());
            } else {
                r.setPromedio(0.0);
            }
        }
        return resumen;
    }

    @Transactional(readOnly = true)
    public DetalleValoracionDTO obtenerDetallePorTurno(Long turnoId) {
        DetalleValoracionDTO detalle = new DetalleValoracionDTO();

        // A. Inicializar el mapa de estrellas
        Map<Integer, Long> distribucion = new HashMap<>();
        for (int i = 1; i <= 5; i++) {
            distribucion.put(i, 0L);
        }

        // B. Llenar distribución desde la BD
        List<Object[]> resultadosBD = reseñaRepository.contarDistribucionEstrellasPorTurno(turnoId);
        long totalResenas = 0;
        double sumaTotalEstrellas = 0;

        for (Object[] fila : resultadosBD) {
            // 1. Obtenemos el Enum directamente
        	Valoracion valEnum = (Valoracion) fila[0]; 
            Long cantidad = (Long) fila[1];
            
            // CORRECCIÓN: Sumamos 1 para que el rango sea 1-5
            int valorNumerico = valEnum.ordinal() + 1; 
            
            distribucion.put(valorNumerico, cantidad);
            totalResenas += cantidad;
            sumaTotalEstrellas += (valorNumerico * cantidad);
        }

        detalle.setDistribucionEstrellas(distribucion);
        detalle.setTotalResenas(totalResenas);

        // C. Calcular promedio
        if (totalResenas > 0) {
            double promedio = sumaTotalEstrellas / totalResenas;
            BigDecimal bd = new BigDecimal(promedio).setScale(1, RoundingMode.HALF_UP);
            detalle.setPromedioGeneral(bd.doubleValue());
        } else {
            detalle.setPromedioGeneral(0.0);
        }

        // D. Comentarios estructurados
        List<Reseña> comentariosBD = reseñaRepository.buscarComentariosValidosPorTurno(turnoId);
        List<ComentarioDTO> comentariosDTO = comentariosBD.stream().map(r -> {
            ComentarioDTO dto = new ComentarioDTO();
            if (r.getCliente() != null && r.getCliente().getPersona() != null) {
                dto.setClienteNombre(r.getCliente().getPersona().getNombre() + " " + 
                                     r.getCliente().getPersona().getApellido());
            } else {
                dto.setClienteNombre("Usuario Anónimo");
            }
            if (r.getTurno() != null) {
                dto.setFecha(r.getTurno().getFechaHora()); 
            }
            if (r.getValoracion() != null) {
                dto.setValoracion(r.getValoracion().ordinal()+1);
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