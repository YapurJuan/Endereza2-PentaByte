package pentabyte.endereza2.config;

import com.mercadopago.MercadoPagoConfig;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MercadoPagoConfiguracion {
	@Value("${mercadopago.access.token}")
    private String accessToken;

    @PostConstruct
    public void initMercadoPago() {
        try {
            // Se ejecuta automáticamente una sola vez al arrancar el backend
            MercadoPagoConfig.setAccessToken(accessToken);
            System.out.println("====== MERCADO PAGO SDK INICIALIZADO CORRECTAMENTE ======");
        } catch (Exception e) {
            System.err.println("Error al inicializar el SDK de Mercado Pago: " + e.getMessage());
        }
    }
}
