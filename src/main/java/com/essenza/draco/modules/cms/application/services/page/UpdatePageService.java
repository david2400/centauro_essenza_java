package com.essenza.draco.modules.cms.application.services.page;

import com.essenza.draco.modules.cms.application.dto.page.PageDto;
import com.essenza.draco.modules.cms.application.dto.page.UpdatePageDto;
import com.essenza.draco.shared.exceptions.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.cms.application.input.page.UpdatePageUseCase;

/** Edita la página; un slug o título nuevo se normaliza y se valida único. */
@Service
public class UpdatePageService implements UpdatePageUseCase {

    private final PageSupport support;

    public UpdatePageService(PageSupport support) {
        this.support = support;
    }

    @Override
    @Transactional
    public PageDto update(Long id, UpdatePageDto input) {
        support.repository.findById(id).orElseThrow(() -> new NotFoundException("Page not found: " + id));

        if (input.getSlug() != null && !input.getSlug().isBlank()) {
            String slug = support.slugify(input.getSlug());
            support.ensureSlugIsUnique(slug, id);
            input.setSlug(slug);
        } else if (input.getTitle() != null && !input.getTitle().isBlank()) {
            String slug = support.slugify(input.getTitle());
            support.ensureSlugIsUnique(slug, id);
            input.setSlug(slug);
        }

        return support.repository.update(id, input);
    }
}
