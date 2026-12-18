package com.essenza.draco.modules.marketplace.application.input.commission;

/** Devenga una comisión (cada una en su transacción cuando la llama el trabajo diario). */
public interface AccrueCommissionUseCase {

    boolean accrueOne(long commissionId);
}
