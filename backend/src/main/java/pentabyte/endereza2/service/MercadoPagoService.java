
package pentabyte.endereza2.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.mercadopago.client.payment.PaymentClient;
import com.mercadopago.client.preference.PreferenceBackUrlsRequest;
import com.mercadopago.client.preference.PreferenceClient;
import com.mercadopago.client.preference.PreferenceItemRequest;
import com.mercadopago.client.preference.PreferenceRequest;
import com.mercadopago.resources.payment.Payment;
import com.mercadopago.resources.preference.Preference;
import com.mercadopago.exceptions.MPApiException;
import com.mercadopago.exceptions.MPException;


import pentabyte.endereza2.dto.PagoResponseDTO;

@Service
public class MercadoPagoService {

	public PagoResponseDTO crearPreferenciaPago(String titulo, BigDecimal precioTotal, String externalReference) {
		try {
            // 1. Armamos el "carrito" de cobro
            PreferenceItemRequest itemRequest = PreferenceItemRequest.builder()
                    .title(titulo)
                    .quantity(1)
                    .unitPrice(precioTotal)
                    .currencyId("ARS")
                    .build();

            List<PreferenceItemRequest> items = new ArrayList<>();
            items.add(itemRequest);

            // 2. A dónde mandar al paciente después de poner la tarjeta
            PreferenceBackUrlsRequest backUrls = PreferenceBackUrlsRequest.builder()
            		.success("https://www.tusitio.com/pago-exitoso")
                    .pending("https://www.tusitio.com/pago-pendiente")
                    .failure("https://www.tusitio.com/pago-fallido")
                    .build();

            // 3. Empaquetamos todo y pasamos el ID de la reserva en el externalReference
            PreferenceRequest preferenceRequest = PreferenceRequest.builder()
                    .items(items)
                    .backUrls(backUrls)
                    .autoReturn("approved")
                    .externalReference(externalReference)
                    .notificationUrl("https://manger-exemption-skater.ngrok-free.dev/api/pagos/webhook")
                    .build();


            PreferenceClient client = new PreferenceClient();
            Preference preference = client.create(preferenceRequest);

            // Instanciamos y devolvemos tu DTO con los datos reales de Mercado Pago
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

