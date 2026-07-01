package pentabyte.endereza2.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import pentabyte.endereza2.dto.ReembolsoDTO;
import pentabyte.endereza2.entity.Reembolso;
import pentabyte.endereza2.enums.TipoReembolso;
import pentabyte.endereza2.repository.ReembolsoRepository;

@Service
public class ReembolsoService {

    private final ReembolsoRepository reembolsoRepository;

    public ReembolsoService(ReembolsoRepository reembolsoRepository) {
        this.reembolsoRepository = reembolsoRepository;
    }

    public List<ReembolsoDTO> obtenerReembolsosEnDinero() {
        return this.reembolsoRepository.findByTipoReembolsoOrderByFechaCreacionDesc(TipoReembolso.DINERO)
        		.stream().map(r -> ReembolsoDTO.fromEntity(r)).collect(Collectors.toList());
    }
    
    public List<ReembolsoDTO> obtenerReembolsosDineroPorDni(String dni) {
        if (dni == null || dni.trim().isEmpty()) {
            throw new RuntimeException("El dni ingresado no corresponde a un usuario registrado en el sistema");
        }
        return this.reembolsoRepository.findReembolsosDineroByDni(TipoReembolso.DINERO, dni)
        		.stream().map(r -> ReembolsoDTO.fromEntity(r)).collect(Collectors.toList());
    }
    
    @Transactional
    public ReembolsoDTO cambiarEstadoPago(Long id) {
    	Reembolso reembolso = this.reembolsoRepository.findById(id)
    			.orElseThrow(() -> new RuntimeException("No se encontro un reembolso con id: " + id));
    	reembolso.setPagado(!reembolso.isPagado());
    	this.reembolsoRepository.save(reembolso);
    	return ReembolsoDTO.fromEntity(reembolso);
    }
}
