package com.essenza.draco.modules.catalog.application.services.attribute;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.essenza.draco.modules.catalog.application.dto.attribute.ProductTemplateDto;
import com.essenza.draco.modules.catalog.application.dto.attribute.SaveProductTemplateDto;
import com.essenza.draco.modules.catalog.application.input.attribute.CreateProductTemplateUseCase;
import com.essenza.draco.modules.catalog.application.input.attribute.DeleteProductTemplateUseCase;
import com.essenza.draco.modules.catalog.application.input.attribute.FindProductTemplateByIdUseCase;
import com.essenza.draco.modules.catalog.application.input.attribute.FindProductTemplatesUseCase;
import com.essenza.draco.modules.catalog.application.input.attribute.ManageProductTemplatesUseCase;
import com.essenza.draco.modules.catalog.application.input.attribute.UpdateProductTemplateUseCase;
import com.essenza.draco.modules.catalog.application.output.repository.AttributeRepository;
import com.essenza.draco.modules.catalog.application.output.repository.ProductTemplateRepository;

/**
 * Fachada delegante de las plantillas de producto: la lógica vive en los servicios por operación
 * de este paquete (las anotaciones transaccionales aplican ahí). El constructor crudo existe para
 * las pruebas que arman el servicio a mano; en producción Spring usa el constructor con los
 * servicios por operación.
 */
@Service
public class ManageProductTemplatesService implements ManageProductTemplatesUseCase {

    private final FindProductTemplatesUseCase findTemplates;
    private final FindProductTemplateByIdUseCase findTemplateById;
    private final CreateProductTemplateUseCase createTemplate;
    private final UpdateProductTemplateUseCase updateTemplate;
    private final DeleteProductTemplateUseCase deleteTemplate;

    @Autowired
    public ManageProductTemplatesService(FindProductTemplatesUseCase findTemplates, FindProductTemplateByIdUseCase findTemplateById,
                                         CreateProductTemplateUseCase createTemplate, UpdateProductTemplateUseCase updateTemplate,
                                         DeleteProductTemplateUseCase deleteTemplate) {
        this.findTemplates = findTemplates;
        this.findTemplateById = findTemplateById;
        this.createTemplate = createTemplate;
        this.updateTemplate = updateTemplate;
        this.deleteTemplate = deleteTemplate;
    }

    /** Constructor crudo para las pruebas que arman el servicio a mano. */
    public ManageProductTemplatesService(ProductTemplateRepository templates, AttributeRepository attributes,
                                         ProductTemplateDtosService templateDtos) {
        ProductTemplateCrudSupport support = new ProductTemplateCrudSupport(templates, attributes, templateDtos);
        this.findTemplates = new FindProductTemplatesService(support);
        this.findTemplateById = new FindProductTemplateByIdService(support);
        this.createTemplate = new CreateProductTemplateService(support);
        this.updateTemplate = new UpdateProductTemplateService(support);
        this.deleteTemplate = new DeleteProductTemplateService(support);
    }

    @Override
    public List<ProductTemplateDto> findAll() {
        return findTemplates.findAll();
    }

    @Override
    public Optional<ProductTemplateDto> findById(Long id) {
        return findTemplateById.findById(id);
    }

    @Override
    public ProductTemplateDto create(SaveProductTemplateDto input) {
        return createTemplate.create(input);
    }

    @Override
    public ProductTemplateDto update(Long id, SaveProductTemplateDto input) {
        return updateTemplate.update(id, input);
    }

    @Override
    public void delete(Long id) {
        deleteTemplate.delete(id);
    }
}
