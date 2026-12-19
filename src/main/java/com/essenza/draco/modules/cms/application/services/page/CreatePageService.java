package com.essenza.draco.modules.cms.application.services.page;

import com.essenza.draco.modules.cms.application.dto.page.CreatePageDto;
import com.essenza.draco.modules.cms.application.dto.page.PageDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.cms.application.input.page.CreatePageUseCase;

/** Crea la página derivando el slug del título si falta; borrador por defecto. */
@Service
public class CreatePageService implements CreatePageUseCase {

    private final PageSupport support;

    public CreatePageService(PageSupport support) {
        this.support = support;
    }

    @Override
    @Transactional
    public PageDto create(CreatePageDto input) {
        String slug = support.resolveSlug(input.getSlug(), input.getTitle());
        support.ensureSlugIsUnique(slug, null);
        input.setSlug(slug);

        if (input.getStatus() == null || input.getStatus().isBlank()) {
            input.setStatus("DRAFT");
        }

        return support.repository.create(input);
    }
}
