package pentabyte.endereza2.service;

import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pentabyte.endereza2.dto.EstadisticasFinancierasDto;
import pentabyte.endereza2.dto.EstadisticasDemandaDto;
import pentabyte.endereza2.dto.EstadisticasReseñasDto;
import pentabyte.endereza2.repository.ReservaRepository;
import pentabyte.endereza2.repository.SuscripcionRepository;
import java.math.BigDecimal;
import org.springframework.beans.factory.annotation.Autowired; // Nota: La 'w' va en minúscula
import java.math.RoundingMode;
@Service
public class EstadisticasServices {
    @Autowired
    private ReservaRepository reservaRepository;
    @Autowired
    private SuscripcionRepository suscripcionRepository;

    public EstadisticasFinancierasDto traerDtoFinancieros(){
        EstadisticasFinancierasDto dto = new EstadisticasFinancierasDto();
        // 1. INGRESOS REALES (La plata que ya entró)
        BigDecimal ingresosAbonos = suscripcionRepository.sumarIngresosPorAbonos();
        BigDecimal ingresosIndividuales = reservaRepository.sumarIngresosPorReservasIndividuales();
        BigDecimal ingresosTotales = ingresosAbonos.add(ingresosIndividuales);
        dto.setTotalAbonos(ingresosAbonos);
        dto.setTotalReservasIndividuales(ingresosIndividuales);
        dto.setIngresosTotales(ingresosTotales);
        
        // 2. EXPECTATIVA FINANCIERA (La plata que debería haber entrado)
        BigDecimal costoTotalAbonos = suscripcionRepository.sumarCostoTotalAbonos();
        BigDecimal costoTotalIndividuales = reservaRepository.sumarCostoTotalReservasIndividuales();

        // 3. CÁLCULO DE DEUDA (Costo total - Ingresos reales = Lo que falta cobrar)
        BigDecimal deudaAbonos = costoTotalAbonos.subtract(ingresosAbonos);
        BigDecimal deudaIndividuales = costoTotalIndividuales.subtract(ingresosIndividuales);
        
        dto.setDeudaAbonos(deudaAbonos);
        dto.setDeudaReservasIndividuales(deudaIndividuales);
        dto.setDineroACobrarTotal(deudaAbonos.add(deudaIndividuales));

        // 4. PORCENTAJES PARA EL GRÁFICO DE TORTA
        if (ingresosTotales.compareTo(BigDecimal.ZERO) > 0) {
            double porcAbonos = ingresosAbonos.multiply(new BigDecimal("100"))
                    .divide(ingresosTotales, 2, RoundingMode.HALF_UP).doubleValue();
            double porcIndividuales = ingresosIndividuales.multiply(new BigDecimal("100"))
                    .divide(ingresosTotales, 2, RoundingMode.HALF_UP).doubleValue();

            dto.setPorcentajeAbonos(porcAbonos);
            dto.setPorcentajeReservasIndividuales(porcIndividuales);
        } else {
            dto.setPorcentajeAbonos(0.0);
            dto.setPorcentajeReservasIndividuales(0.0);
        }

        return dto;
    }
    
    
    public EstadisticasDemandaDto traerDtoDemanda() {
        EstadisticasDemandaDto dto = new EstadisticasDemandaDto();
        
        // 1. Buscamos los datos crudos en el repositorio
        List<Object[]> resultados = reservaRepository.contarReservasPorActividad();
        
        // 2. Separamos los nombres y los números en las dos listas de nuestro DTO
        for (Object[] fila : resultados) {
            String nombreActividad = (String) fila[0];
            Long cantidadReservas = (Long) fila[1];
            
            dto.getLabels().add(nombreActividad);
            dto.getData().add(cantidadReservas);
        }
        
        return dto;
    }
}

