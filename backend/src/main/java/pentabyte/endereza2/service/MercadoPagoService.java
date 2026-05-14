package pentabyte.endereza2.service;

import com.mercadopago.MercadoPagoConfig;
import com.mercadopago.client.preference.PreferenceBackUrlsRequest;
import com.mercadopago.client.preference.PreferenceClient;
import com.mercadopago.client.preference.PreferenceItemRequest;
import com.mercadopago.client.preference.PreferenceRequest;
import com.mercadopago.resources.preference.Preference;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Collections;

@Service
public class MercadoPagoService {

    // Spring Boot lee automáticamente el token del application.properties
    @Value("${mercadopago.access-token}")
    private String accessToken;

    @PostConstruct
    public void init() {
        // Inicializamos el SDK con tu credencial al arrancar la app
        MercadoPagoConfig.setAccessToken(accessToken);
    }

    public String crearPreferenciaDePago(Long suscripcionId, Double montoACobrar) {
        try {
            // 1. Armamos el ítem a cobrar (La suscripción o seña)
            PreferenceItemRequest itemRequest = PreferenceItemRequest.builder()
                    .title("Suscripción Kinesiología - Endereza2")
                    .quantity(1)
                    .unitPrice(new BigDecimal(montoACobrar))
                    .currencyId("ARS")
                    .build();

            // 2. Definimos a dónde vuelve Angular después de que el paciente paga
            PreferenceBackUrlsRequest backUrls = PreferenceBackUrlsRequest.builder()
                    .success("http://localhost:4200/pago-exitoso") // Ruta de tu componente Angular
                    .pending("http://localhost:4200/pago-pendiente")
                    .failure("http://localhost:4200/pago-fallido")
                    .build();

            // 3. Ensamblamos la Preferencia
            PreferenceRequest preferenceRequest = PreferenceRequest.builder()
                    .items(Collections.singletonList(itemRequest))
                    .backUrls(backUrls)
                    .autoReturn("approved") // Vuelve al success automáticamente si se aprueba
                    .externalReference(suscripcionId.toString()) // ¡CLAVE! Guardamos el ID de la suscripción para el Webhook
                    .build();

            // 4. Enviamos la petición a la API de Mercado Pago
            PreferenceClient client = new PreferenceClient();
            Preference preference = client.create(preferenceRequest);

            // 5. Retornamos la URL de pago (init_point)
            return preference.getInitPoint();

        } catch (Exception e) {
            throw new RuntimeException("Error al generar el link de pago: " + e.getMessage());
        }
    }
}
