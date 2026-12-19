package com.essenza.draco.modules.cms.application.services.page;

import java.util.Optional;

import com.essenza.draco.modules.cms.application.dto.page.PageDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.cms.application.input.page.FindPageByIdUseCase;

/** Detalle de una página. */
@Service
public class FindPageByIdService implements FindPageByIdUseCase {

    private final PageSupport support;

    public FindPageByIdService(PageSupport support) {
        this.support = support;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<PageDto> findById(Long id) {
        return support.repository.findById(id);
    }
}
