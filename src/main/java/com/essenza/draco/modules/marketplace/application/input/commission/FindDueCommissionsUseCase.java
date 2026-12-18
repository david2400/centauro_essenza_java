package com.essenza.draco.modules.marketplace.application.input.commission;

import java.util.List;

/** Comisiones pendientes cuya fecha de devengo ya llegó. */
public interface FindDueCommissionsUseCase {

    List<Long> dueIds();
}
