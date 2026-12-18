package com.essenza.draco.modules.marketplace.application.input.seller;

import java.util.List;

import com.essenza.draco.modules.marketplace.application.dto.OfferDtos.SellerOptionDto;

/** Buscador ligero de vendedores para formularios. Excluye cerrados. */
public interface LookupSellersUseCase {

    List<SellerOptionDto> lookup(String q, String kind);
}
