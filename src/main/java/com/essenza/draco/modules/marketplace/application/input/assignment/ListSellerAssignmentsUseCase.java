package com.essenza.draco.modules.marketplace.application.input.assignment;

import java.util.List;

import com.essenza.draco.modules.marketplace.application.dto.PlanDtos.AssignmentDto;

/** Vigencias de planes del vendedor: programadas, vigente, terminadas y canceladas. */
public interface ListSellerAssignmentsUseCase {

    List<AssignmentDto> list(long sellerId);
}
