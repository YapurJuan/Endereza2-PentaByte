package pentabyte.endereza2.dto;

public class SuscripcionRequest {
    private long idCliente;
    private List<Long> turnos;
    private String estadoPago;

    public long getIdCliente(){
        return this.idCliente;
    }
    
    public long idTurno(){
        return this.idTurno;
    }
}
