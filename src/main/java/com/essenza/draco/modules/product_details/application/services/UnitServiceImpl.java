package com.essenza.draco.modules.product_details.application.services;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.essenza.draco.modules.product_details.application.dto.unit.SaveUnitDto;
import com.essenza.draco.modules.product_details.application.dto.unit.UnitConversionDto;
import com.essenza.draco.modules.product_details.application.dto.unit.UnitDto;
import com.essenza.draco.modules.product_details.application.input.unit.ManageUnitsUseCase;
import com.essenza.draco.modules.product_details.application.output.repository.UnitRepository;
import com.essenza.draco.modules.product_details.application.services.unit.ConvertUnitService;
import com.essenza.draco.modules.product_details.application.services.unit.CreateUnitService;
import com.essenza.draco.modules.product_details.application.services.unit.DeleteUnitService;
import com.essenza.draco.modules.product_details.application.services.unit.GetUnitService;
import com.essenza.draco.modules.product_details.application.services.unit.ListUnitsService;
import com.essenza.draco.modules.product_details.application.services.unit.LookupUnitsService;
import com.essenza.draco.modules.product_details.application.services.unit.UnitSupport;
import com.essenza.draco.modules.product_details.application.services.unit.UpdateUnitService;
import com.essenza.draco.shared.common.lookup.LookupRequest;

/**
 * Fachada del catálogo de unidades: delega cada operación en su servicio especializado.
 * El constructor crudo compone los servicios internamente para las pruebas; en producción
 * Spring inyecta los servicios por operación, que llevan las anotaciones transaccionales.
 */
@Service
public class UnitServiceImpl implements ManageUnitsUseCase {

    private final ListUnitsService listService;
    private final GetUnitService getService;
    private final CreateUnitService createService;
    private final UpdateUnitService updateService;
    private final DeleteUnitService deleteService;
    private final ConvertUnitService convertService;
    private final LookupUnitsService lookupService;

    @Autowired
    public UnitServiceImpl(ListUnitsService listService, GetUnitService getService, CreateUnitService createService,
                           UpdateUnitService updateService, DeleteUnitService deleteService, ConvertUnitService convertService,
                           LookupUnitsService lookupService) {
        this.listService = listService;
        this.getService = getService;
        this.createService = createService;
        this.updateService = updateService;
        this.deleteService = deleteService;
        this.convertService = convertService;
        this.lookupService = lookupService;
    }

    /** Constructor crudo para las pruebas: compone los servicios sin transacciones. */
    public UnitServiceImpl(UnitRepository units) {
        UnitSupport support = new UnitSupport(units);
        GetUnitService get = new GetUnitService(support);
        this.listService = new ListUnitsService(support);
        this.getService = get;
        this.createService = new CreateUnitService(support, get);
        this.updateService = new UpdateUnitService(support, get);
        this.deleteService = new DeleteUnitService(support);
        this.convertService = new ConvertUnitService(support);
        this.lookupService = new LookupUnitsService(support);
    }

    @Override
    public List<UnitDto> list(String dimension, boolean includeInactive) {
        return listService.list(dimension, includeInactive);
    }

    @Override
    public UnitDto get(Long id) {
        return getService.get(id);
    }

    @Override
    public UnitDto create(SaveUnitDto input) {
        return createService.create(input);
    }

    @Override
    public UnitDto update(Long id, SaveUnitDto input) {
        return updateService.update(id, input);
    }

    @Override
    public void delete(Long id) {
        deleteService.delete(id);
    }

    @Override
    public UnitConversionDto convert(BigDecimal value, String from, String to) {
        return convertService.convert(value, from, to);
    }

    @Override
    public List<UnitDto> lookup(LookupRequest request, List<String> dimensions) {
        return lookupService.lookup(request, dimensions);
    }
}
