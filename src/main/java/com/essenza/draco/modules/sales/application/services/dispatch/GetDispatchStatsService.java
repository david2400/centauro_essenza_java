package com.essenza.draco.modules.sales.application.services.dispatch;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.sales.application.dto.dispatch.DispatchDtos.DispatchStatsDto;
import com.essenza.draco.modules.sales.application.dto.dispatch.DispatchDtos.SellerLoadDto;
import com.essenza.draco.modules.sales.application.input.dispatch.GetDispatchStatsUseCase;
import com.essenza.draco.modules.sales.application.output.repository.DispatchBoard;
import com.essenza.draco.shared.security.RequestActor;

@Service
public class GetDispatchStatsService implements GetDispatchStatsUseCase {

    private final DispatchSupport support;

    public GetDispatchStatsService(DispatchSupport support) {
        this.support = support;
    }

    @Override
    @Transactional(readOnly = true)
    public DispatchStatsDto stats() {
        RequestActor actor = support.actors.current().requireAny("VENTAS.VER", "VENTAS.GESTIONAR");
        DispatchBoard.Stats s = support.board.stats(actor.companyId(), LocalDate.now(support.clock));
        BigDecimal rate = s.shipped30() == 0 ? null
                : BigDecimal.valueOf(s.onTime30() * 100L).divide(BigDecimal.valueOf(s.shipped30()), 1, RoundingMode.HALF_UP);
        return new DispatchStatsDto(s.toShip(), s.overdue(), s.dueToday(), s.inTransit(), s.delivered30(), s.shipped30(),
                s.onTime30(), rate, s.withoutShipBy(), s.bySeller().stream()
                        .map(l -> new SellerLoadDto(l.sellerId(), l.sellerName(), l.thirdParty(), l.toShip(), l.overdue()))
                        .toList());
    }
}
