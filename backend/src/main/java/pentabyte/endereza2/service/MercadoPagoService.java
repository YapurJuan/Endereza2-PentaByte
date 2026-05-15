
package pentabyte.endereza2.service;

import com.mercadopago.client.preference.PreferenceClient;
import com.mercadopago.client.preference.PreferenceItemRequest;
import com.mercadopago.client.preference.PreferenceRequest;
import com.mercadopago.resources.preference.Preference;
import com.mercadopago.exceptions.MPException;
import com.mercadopago.exceptions.MPApiException;

import org.springframework.stereotype.Service;
import pentabyte.endereza2.dto.DetalleCobroDTO; 
import pentabyte.endereza2.dto.PagoResponseDTO;

import java.util.ArrayList;
import java.util.List;

@Service
public class MercadoPagoService {

	public PagoResponseDTO crearPreferenciaPago(DetalleCobroDTO detalle) {
		try {
            //  Armamos el "Item" (lo que se está cobrando) con los datos de tu entidad Actividad
				PreferenceItemRequest itemRequest = PreferenceItemRequest.builder()
                .title(detalle.descripcion())
                .quantity(1)
                .currencyId("ARS")
                .unitPrice(detalle.montoFinal())
                .build();
                
	            //  Metemos el item en la lista de compras (exigencia de la API)
            	List<PreferenceItemRequest> items = new ArrayList<>();
            	items.add(itemRequest);
	            //  Creamos la petición de la preferencia
            	PreferenceRequest preferenceRequest = PreferenceRequest.builder()
                .items(items)
                .build();
	            //  Instanciamos el cliente de Mercado Pago y enviamos la petición
            	PreferenceClient client = new PreferenceClient();
	            Preference preference = client.create(preferenceRequest);

	            String preferenceId = preference.getId();
	            String initPoint = preference.getInitPoint();
	            //  Retornamos el initPoint (El link para pagar)
	            return new PagoResponseDTO(preferenceId, initPoint);

	        } catch (MPException | MPApiException e) {
	            e.printStackTrace();
	            throw new RuntimeException("Error al generar la preferencia de Mercado Pago: " + e.getMessage());
        }
    }
}

