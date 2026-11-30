package com.essenza.draco.shared.common.bookings;

import java.util.Collection;
import java.util.Set;

/**
 * Productos que son servicios con agenda (citas): no llevan inventario y se venden reservando fecha y hora, no desde el
 * carrito. Lo implementa el módulo de reservas; lo consultan el inventario y la tienda en línea.
 */
public interface ServiceProducts {

    /** ¿El producto es un servicio (activo o no)? Los servicios no reservan ni descuentan stock. */
    boolean isService(long productId);

    /** Los SKU de la lista que son de un servicio. */
    Set<Long> serviceSkus(Collection<Long> skuIds);
}
