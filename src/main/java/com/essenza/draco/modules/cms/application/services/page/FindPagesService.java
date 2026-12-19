package com.essenza.draco.modules.cms.application.services.page;

import java.util.List;

import com.essenza.draco.modules.cms.application.dto.page.PageDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.cms.application.input.page.FindPagesUseCase;

/** Todas las páginas. */
@Service
public class FindPagesService implements FindPagesUseCase {

    private final PageSupport support;

    public FindPagesService(PageSupport support) {
        this.support = support;
    }

    @Override
    @Transactional(readOnly = true)
    public List<PageDto> findAll() {
        return support.repository.findAll();
    }
}
