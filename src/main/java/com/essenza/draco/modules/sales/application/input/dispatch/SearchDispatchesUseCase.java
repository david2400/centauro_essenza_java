package com.essenza.draco.modules.sales.application.input.dispatch;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.essenza.draco.modules.sales.application.dto.dispatch.DispatchDtos.DispatchRowDto;

/** Tablero de despachos por vista (pendientes, en tránsito, entregados, demorados). */
public interface SearchDispatchesUseCase {

    Page<DispatchRowDto> search(String view, String seller, String q, Pageable pageable);
}
