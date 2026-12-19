package com.essenza.draco.modules.sales.application.services.storefront;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.ProductCardDto;
import com.essenza.draco.modules.sales.application.input.storefront.GetBoughtTogetherUseCase;
import com.essenza.draco.shared.exceptions.NotFoundException;

@Service
public class GetBoughtTogetherService implements GetBoughtTogetherUseCase {

    private final StorefrontSupport support;

    public GetBoughtTogetherService(StorefrontSupport support) {
        this.support = support;
    }

    /**
     * "Comprados juntos": lo que más se llevó en las mismas compras pagadas que este producto el último año, como
     * tarjetas. Vacío si todavía no hay suficientes compras (la tienda muestra otra cosa).
     */
    @Override
    @Transactional(readOnly = true)
    public List<ProductCardDto> boughtTogether(String slugOrId, Integer size) {
        long company = support.company();
        if (slugOrId == null || !slugOrId.matches("[A-Za-z0-9-]{1,160}")) {
            throw new NotFoundException("Producto no encontrado.");
        }
        long id = support.read.productBySlug(slugOrId).orElseThrow(() -> new NotFoundException("Producto no encontrado."));
        int limit = size == null || size <= 0 ? 4 : Math.min(size, StorefrontSupport.MAX_TOGETHER);
        LocalDateTime since = LocalDateTime.ofInstant(support.clock.instant().minus(StorefrontSupport.TOGETHER_WINDOW),
                java.time.ZoneOffset.UTC);
        List<Long> ids = support.read.boughtTogether(company, support.currency, id, since, StorefrontSupport.MIN_TOGETHER_BASKETS,
                limit);
        return ids.isEmpty() ? List.of() : support.cards(company, ids);
    }
}
