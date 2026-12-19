package com.essenza.draco.modules.product_details.application.services.unit;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.product_details.application.dto.unit.UnitDto;
import com.essenza.draco.modules.product_details.application.input.unit.LookupUnitsUseCase;
import com.essenza.draco.modules.product_details.domain.model.unit.UnitDimension;
import com.essenza.draco.modules.product_details.domain.model.unit.UnitOfMeasure;
import com.essenza.draco.shared.common.lookup.LookupRequest;

/** Búsqueda ligera (activas) por código, símbolo o nombre. */
@Service
public class LookupUnitsService implements LookupUnitsUseCase {

    private final UnitSupport support;

    public LookupUnitsService(UnitSupport support) {
        this.support = support;
    }

    @Override
    @Transactional(readOnly = true)
    public List<UnitDto> lookup(LookupRequest request, List<String> dimensions) {
        Set<UnitDimension> filter = dimensions == null ? Set.of()
                : dimensions.stream().filter(d -> d != null && !d.isBlank()).map(UnitDimension::parse).collect(Collectors.toSet());
        String q = request.q().toLowerCase(Locale.ROOT);
        List<UnitOfMeasure> all = support.units.findAll();
        Map<Long, Long> usage = support.units.usageCounts();
        return all.stream()
                .filter(u -> request.byIds() ? request.ids().contains(u.getId())
                        : u.isActive() && (filter.isEmpty() || filter.contains(u.getDimension()))
                        && (q.isEmpty() || u.getCode().contains(q) || u.getSymbol().toLowerCase(Locale.ROOT).contains(q)
                        || u.getName().toLowerCase(Locale.ROOT).contains(q)))
                .sorted(UnitSupport.ORDER)
                .limit(request.limit())
                .map(u -> UnitSupport.toDto(u, all, usage))
                .toList();
    }
}
