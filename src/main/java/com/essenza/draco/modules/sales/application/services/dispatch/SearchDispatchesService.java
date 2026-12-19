package com.essenza.draco.modules.sales.application.services.dispatch;

import java.time.LocalDate;
import java.util.Locale;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.sales.application.dto.dispatch.DispatchDtos.DispatchRowDto;
import com.essenza.draco.modules.sales.application.input.dispatch.SearchDispatchesUseCase;
import com.essenza.draco.modules.sales.application.output.repository.DispatchBoard.Filter;
import com.essenza.draco.shared.security.RequestActor;

@Service
public class SearchDispatchesService implements SearchDispatchesUseCase {

    private final DispatchSupport support;

    public SearchDispatchesService(DispatchSupport support) {
        this.support = support;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<DispatchRowDto> search(String view, String seller, String q, Pageable pageable) {
        RequestActor actor = support.actors.current().requireAny("VENTAS.VER", "VENTAS.GESTIONAR");
        String v = view == null || view.isBlank() ? "TO_SHIP" : view.trim().toUpperCase(Locale.ROOT);
        if (!DispatchSupport.VIEWS.contains(v)) {
            throw new IllegalArgumentException("Vista no válida: " + view + " (TO_SHIP, OVERDUE, DUE_TODAY, IN_TRANSIT, DELIVERED o ALL).");
        }
        String s = seller == null || seller.isBlank() ? null : seller.trim();
        if (s != null && !"own".equalsIgnoreCase(s) && !s.matches("\\d{1,18}")) {
            throw new IllegalArgumentException("Vendedor no válido: usa \"own\" o el id del vendedor.");
        }
        LocalDate today = LocalDate.now(support.clock);
        return support.board.search(actor.companyId(), new Filter(v, s, q), today, pageable).map(r -> DispatchSupport.dto(r, today));
    }
}
