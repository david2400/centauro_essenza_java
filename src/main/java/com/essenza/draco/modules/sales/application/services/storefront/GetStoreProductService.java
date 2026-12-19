package com.essenza.draco.modules.sales.application.services.storefront;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.OptionDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.ProductDetailDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.PromotionBadgeDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.SellerReputationDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.SkuDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.SpecDto;
import com.essenza.draco.modules.sales.application.input.storefront.GetStoreProductUseCase;
import com.essenza.draco.modules.sales.application.output.storefront.StorefrontReadStore.ProductRow;
import com.essenza.draco.modules.sales.domain.model.storefront.ProductSpec;
import com.essenza.draco.shared.common.promotions.Promotions.PromotionRule;
import com.essenza.draco.shared.exceptions.NotFoundException;

@Service
public class GetStoreProductService implements GetStoreProductUseCase {

    private final StorefrontSupport support;

    public GetStoreProductService(StorefrontSupport support) {
        this.support = support;
    }

    @Override
    @Transactional(readOnly = true)
    public ProductDetailDto product(String slugOrId) {
        long company = support.company();
        if (slugOrId == null || !slugOrId.matches("[A-Za-z0-9-]{1,160}")) {
            throw new NotFoundException("Producto no encontrado.");
        }
        Long id = support.read.productBySlug(slugOrId).orElseThrow(() -> new NotFoundException("Producto no encontrado."));
        ProductRow row = support.read.products(List.of(id)).get(id);
        List<StorefrontSupport.SkuView> views = support.skus(company, List.of(id)).getOrDefault(id, List.of());
        if (row == null || views.isEmpty()) {
            throw new NotFoundException("Este producto no está disponible.");
        }
        List<String> images = new ArrayList<>(support.read.images(List.of(id)).getOrDefault(id, List.of()));
        if (images.isEmpty() && row.imageUrl() != null) {
            images.add(row.imageUrl());
        }
        Map<Long, SellerReputationDto> reputations = support.reputations(company, views.stream().flatMap(v -> v.options().stream())
                .map(OptionDto::sellerId).filter(Objects::nonNull).collect(Collectors.toCollection(java.util.LinkedHashSet::new)));
        List<SpecDto> specs = support.read.specs(List.of(id)).getOrDefault(id, List.of()).stream()
                .map(s -> ProductSpec.of(s.name(), s.value(), s.unit(), s.decimals()))
                .map(s -> new SpecDto(s.name(), s.value(), s.unit())).toList();
        List<PromotionRule> rules = support.activePromotions(company);
        List<PromotionBadgeDto> promotionBadges = rules.isEmpty() ? List.of()
                : support.badges(id, support.categoriesOf(Map.of(id, views)).get(id), views, rules, support.nowLocal(), true);
        return new ProductDetailDto(row.id(), row.slug(), row.name(), row.description(), row.category(), row.brand(), images,
                views.stream().map(v -> new SkuDto(v.skuId(), v.code(), v.name(), v.imageUrl(), v.compareAt(),
                        support.withReputation(v.options(), reputations))).toList(),
                row.brandSlug(), specs, promotionBadges);
    }
}
