package com.essenza.draco.modules.cms.application.services.page;


import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.cms.application.input.page.DeletePageUseCase;

/** Elimina la página. */
@Service
public class DeletePageService implements DeletePageUseCase {

    private final PageSupport support;

    public DeletePageService(PageSupport support) {
        this.support = support;
    }

    @Override
    @Transactional
    public boolean deleteById(Long id) {
        return support.repository.deleteById(id);
    }
}
