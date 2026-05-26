package pentabyte.endereza2.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Value; // Importante para las variables
import org.springframework.stereotype.Service;

import com.mercadopago.client.payment.PaymentClient;
import com.mercadopago.client.preference.PreferenceBackUrlsRequest;
import com.mercadopago.client.preference.PreferenceClient;
import com.mercadopago.client.preference.PreferenceItemRequest;
import com.mercadopago.client.preference.PreferenceRequest;
import com.mercadopago.resources.payment.Payment;
import com.mercadopago.resources.preference.Preference;

import pentabyte.endereza2.dto.PagoResponseDTO;

@Service
public class MercadoPagoService {

    // 1. Traemos la URL dinámica de ngrok desde application.properties
    // (Si no la encuentra en el properties, usa la de ngrok-free por defecto temporalmente)
    @Value("${mercadopago.webhook.url:https://manger-exemption-skater.ngrok-free.dev}")
    private String ngrokUrl;

    // 2. Traemos la URL de tu Angular
    @Value("${frontend.url:http://localhost:4200}")
    private String frontendUrl;

    public PagoResponseDTO crearPreferenciaPago(String titulo, BigDecimal precioTotal, String externalReference) {
        try {
            // A. Armamos el "carrito" de cobro
            PreferenceItemRequest itemRequest = PreferenceItemRequest.builder()
                    .title(titulo)
                    .quantity(1)
                    .unitPrice(precioTotal)
                    .currencyId("ARS")
                    .build();

            List<PreferenceItemRequest> items = new ArrayList<>();
            items.add(itemRequest);

            // B. URLs de retorno apuntando a tu Angular
            PreferenceBackUrlsRequest backUrls = PreferenceBackUrlsRequest.builder()
                    .success(frontendUrl + "/mis-reservas?estado=exitoso")
                    .pending(frontendUrl + "/mis-reservas?estado=pendiente")
                    .failure(frontendUrl + "/mis-reservas?estado=fallido") 
                    .build();

            // C. Empaquetamos todo conectando dinámicamente el webhook
            PreferenceRequest preferenceRequest = PreferenceRequest.builder()
                    .items(items)
                    .backUrls(backUrls)
                    .autoReturn("approved")
                    .externalReference(externalReference)
                    .notificationUrl(ngrokUrl + "/api/pagos/webhook") // <-- Inyectado
                    .build();

            PreferenceClient client = new PreferenceClient();
            Preference preference = client.create(preferenceRequest);

            // Instanciamos y devolvemos tu DTO. Angular solo usa getId(), pero dejamos el initPoint por si a futuro cambiás de diseño.
            return new PagoResponseDTO(preference.getId(), preference.getInitPoint());

        } catch (com.mercadopago.exceptions.MPApiException apiException) {
            System.err.println("❌ ERROR DETALLADO DE MERCADO PAGO: " + apiException.getApiResponse().getContent());
            throw new RuntimeException("Error de Mercado Pago: Api error. Revisar consola.");
        } catch (com.mercadopago.exceptions.MPException e) {
            throw new RuntimeException("Error general de Mercado Pago: " + e.getMessage());
        }
    }

    public Payment obtenerDetallePago(Long idPaymentMercadoPago) {
        try {
            PaymentClient client = new PaymentClient();
            return client.get(idPaymentMercadoPago);
        } catch (Exception e) {
            throw new RuntimeException("Error al consultar el pago en Mercado Pago: " + e.getMessage());
        }
    }
}