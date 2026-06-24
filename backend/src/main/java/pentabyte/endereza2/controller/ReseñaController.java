package pentabyte.endereza2.controller;

import java.util.ArrayList;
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
import pentabyte.endereza2.dto.PublicarReseñaDto;
import pentabyte.endereza2.dto.ModificarReseñaDto;
import pentabyte.endereza2.dto.MisReseñasDto;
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
    @PostMapping("/publicar")
    public ResponseEntity<?> publicarReseña(@RequestBody PublicarReseñaDto reseña) {
        try {
            reseñaService.publicarReseña(reseña);
            // Retornamos un estado 201 Created o un 200 OK con un mapa de confirmación
            Map<String, String> exito = new HashMap<>();
            exito.put("mensaje", "Reseña publicada con éxito.");
            return ResponseEntity.status(HttpStatus.CREATED).body(exito);    
        } catch (Exception e) {
            Map<String, String> respuestaError = new HashMap<>();
            respuestaError.put("error", "No se pudo publicar la reseña del turno.");
            respuestaError.put("detalle", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(respuestaError);
        }
    }
    @GetMapping("/misReseñas/{dni}")
    public ResponseEntity<?> misReseñas(@PathVariable String dni) {
        try {
            // 1. Llamamos al método del servicio (guardamos en 'misReseñas')
            List<MisReseñasDto> misReseñas = reseñaService.misReseñas(dni);
            
            // 2. Retornamos la variable correcta con un estado 200 OK
            return ResponseEntity.status(HttpStatus.OK).body(misReseñas);
        }
        catch (Exception e) {
            // 3. Unificamos el mapa de error con el nombre de variable que usás en el return
            Map<String, String> respuestaError = new HashMap<>();
            respuestaError.put("error", "No se pudieron obtener las reseñas del usuario");
            respuestaError.put("detalle", e.getMessage());
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(respuestaError);
        }
    }
    @PutMapping ("/modificar")
    public ResponseEntity<?> modificarReseña(@RequestBody ModificarReseñaDto modificacion){
        try{
            reseñaService.modificarDatos(modificacion);
            return ResponseEntity.status(HttpStatus.OK).body(new HashMap<>().put("exito","reseña modificada"));
        }
        catch(Exception e){
            Map<String,String> respuesta = new HashMap<>();
            respuesta.put("Error", "No se modifico la reseña");
            respuesta.put("Detalle",e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(respuesta);    
        }
    }
    @DeleteMapping("/eliminarReseña/{idReseña}")
    public ResponseEntity<?> eliminarReseña(@PathVariable Long idReseña) { // 👈 Agregado el <?> y Long con mayúscula
        try {
            reseñaService.eliminarReseña(idReseña);
            
            // Armamos el JSON de respuesta exitosa para el front
            Map<String, String> respuestaExito = new HashMap<>();
            respuestaExito.put("exito", "Reseña eliminada correctamente");
            
            return ResponseEntity.status(HttpStatus.OK).body(respuestaExito); // 👈 Agregado el .body()
        } 
        catch (Exception e) {
            Map<String, String> respuestaError = new HashMap<>();
            respuestaError.put("Error", "No se pudo eliminar la reseña");
            respuestaError.put("Detalle", e.getMessage());
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(respuestaError);
        }    
    }
}
