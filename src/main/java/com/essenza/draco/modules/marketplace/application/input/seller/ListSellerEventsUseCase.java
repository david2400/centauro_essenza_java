package com.essenza.draco.modules.marketplace.application.input.seller;

import java.util.List;

import com.essenza.draco.modules.marketplace.application.dto.SellerDtos.SellerEventDto;

/** Auditoría del vendedor: actor, fecha, acción, estados y motivo. */
public interface ListSellerEventsUseCase {

    List<SellerEventDto> events(long id);
}
