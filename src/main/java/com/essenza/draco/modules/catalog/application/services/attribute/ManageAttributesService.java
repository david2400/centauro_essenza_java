package com.essenza.draco.modules.catalog.application.services.attribute;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.essenza.draco.modules.catalog.application.dto.attribute.AttributeDto;
import com.essenza.draco.modules.catalog.application.dto.attribute.AttributeUsageDto;
import com.essenza.draco.modules.catalog.application.dto.attribute.SaveAttributeDto;
import com.essenza.draco.modules.catalog.application.input.attribute.CreateAttributeUseCase;
import com.essenza.draco.modules.catalog.application.input.attribute.DeleteAttributeUseCase;
import com.essenza.draco.modules.catalog.application.input.attribute.FindAttributeByIdUseCase;
import com.essenza.draco.modules.catalog.application.input.attribute.FindAttributesUseCase;
import com.essenza.draco.modules.catalog.application.input.attribute.GetAttributeUsageUseCase;
import com.essenza.draco.modules.catalog.application.input.attribute.ManageAttributesUseCase;
import com.essenza.draco.modules.catalog.application.input.attribute.UpdateAttributeUseCase;
import com.essenza.draco.modules.catalog.application.output.repository.AttributeRepository;

/**
 * Fachada delegante de los atributos del catálogo: la lógica vive en los servicios por operación
 * de este paquete (las anotaciones transaccionales aplican ahí). El constructor crudo existe para
 * las pruebas que arman el servicio a mano; en producción Spring usa el constructor con los
 * servicios por operación.
 */
@Service
public class ManageAttributesService implements ManageAttributesUseCase {

    private final FindAttributesUseCase findAttributes;
    private final FindAttributeByIdUseCase findAttributeById;
    private final CreateAttributeUseCase createAttribute;
    private final UpdateAttributeUseCase updateAttribute;
    private final DeleteAttributeUseCase deleteAttribute;
    private final GetAttributeUsageUseCase getUsage;

    @Autowired
    public ManageAttributesService(FindAttributesUseCase findAttributes, FindAttributeByIdUseCase findAttributeById,
                                   CreateAttributeUseCase createAttribute, UpdateAttributeUseCase updateAttribute,
                                   DeleteAttributeUseCase deleteAttribute, GetAttributeUsageUseCase getUsage) {
        this.findAttributes = findAttributes;
        this.findAttributeById = findAttributeById;
        this.createAttribute = createAttribute;
        this.updateAttribute = updateAttribute;
        this.deleteAttribute = deleteAttribute;
        this.getUsage = getUsage;
    }

    /** Constructor crudo para las pruebas que arman el servicio a mano. */
    public ManageAttributesService(AttributeRepository attributes, AttributeDtosService attributeDtos) {
        AttributeCrudSupport support = new AttributeCrudSupport(attributes, attributeDtos);
        this.findAttributes = new FindAttributesService(support);
        this.findAttributeById = new FindAttributeByIdService(support);
        this.createAttribute = new CreateAttributeService(support);
        this.updateAttribute = new UpdateAttributeService(support);
        this.deleteAttribute = new DeleteAttributeService(support);
        this.getUsage = new GetAttributeUsageService(support);
    }

    @Override
    public List<AttributeDto> findAll() {
        return findAttributes.findAll();
    }

    @Override
    public Optional<AttributeDto> findById(Long id) {
        return findAttributeById.findById(id);
    }

    @Override
    public AttributeDto create(SaveAttributeDto input) {
        return createAttribute.create(input);
    }

    @Override
    public AttributeDto update(Long id, SaveAttributeDto input) {
        return updateAttribute.update(id, input);
    }

    @Override
    public void delete(Long id) {
        deleteAttribute.delete(id);
    }

    @Override
    public AttributeUsageDto usage(Long id) {
        return getUsage.usage(id);
    }
}
