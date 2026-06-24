package pentabyte.endereza2.dto;
import lombok.Data;
@Data
public class QRRequest {
    private String datosQr;
    public String getDatosQr() { return datosQr; }
    public void setDatosQr(String datosQr) { this.datosQr = datosQr; }
}

