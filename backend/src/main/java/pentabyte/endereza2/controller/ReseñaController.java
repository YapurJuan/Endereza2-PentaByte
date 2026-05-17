package pentabyte.endereza2.controller;

import java.util.HashMap;
import java.util.Map;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import pentabyte.endereza2.entity.Reseña;
import pentabyte.endereza2.repository.ReseñaRepository;
import pentabyte.endereza2.service.ReseñaService;
import pentabyte.endereza2.dto.ReseñaRequest;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reseña")
public class ReseñaController {
    @Autowired
    private ReseñaService reseñaService;
    @Autowired
    private ReseñaRepository reseñaRepository;

    @GetMapping("/traerReseñasPositivas/{idActividad}")
    public ResponseEntity<?> getReseñasPositivas(@PathVariable long idActividad){
        try{
        List<ReseñaRequest> reseñas = this.reseñaService.traerReseñasPositivas(idActividad);
        return ResponseEntity.ok(reseñas);
        }
        catch(Exception e){
            Map<String,String> respuestaError = new HashMap();
            respuestaError.put("error","no se puedieron recuperar las reseñas");
            respuestaError.put("detalle",e.getMessage());
            respuestaError.put("estado","FALLO");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(respuestaError);
            
            
        }    
    }
    

}
