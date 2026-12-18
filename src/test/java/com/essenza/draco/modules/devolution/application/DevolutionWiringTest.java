package com.essenza.draco.modules.devolution.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

import com.essenza.draco.modules.devolution.application.input.evidence.CreateEvidenceUseCase;
import com.essenza.draco.modules.devolution.application.input.evidence.DeleteEvidenceUseCase;
import com.essenza.draco.modules.devolution.application.input.evidence.FindEvidenceByIdUseCase;
import com.essenza.draco.modules.devolution.application.input.evidence.FindEvidencesUseCase;
import com.essenza.draco.modules.devolution.application.input.evidence.UpdateEvidenceUseCase;
import com.essenza.draco.modules.devolution.application.input.flow.AddReturnLineUseCase;
import com.essenza.draco.modules.devolution.application.input.flow.ChangeReturnLineUseCase;
import com.essenza.draco.modules.devolution.application.input.flow.EditReturnUseCase;
import com.essenza.draco.modules.devolution.application.input.flow.FindReturnableUseCase;
import com.essenza.draco.modules.devolution.application.input.flow.GetReturnUseCase;
import com.essenza.draco.modules.devolution.application.input.flow.RemoveReturnLineUseCase;
import com.essenza.draco.modules.devolution.application.input.motive_devolution.CreateMotiveDevolutionUseCase;
import com.essenza.draco.modules.devolution.application.input.motive_devolution.DeleteMotiveDevolutionUseCase;
import com.essenza.draco.modules.devolution.application.input.motive_devolution.FindMotiveDevolutionByIdUseCase;
import com.essenza.draco.modules.devolution.application.input.motive_devolution.FindMotiveDevolutionsUseCase;
import com.essenza.draco.modules.devolution.application.input.motive_devolution.UpdateMotiveDevolutionUseCase;
import com.essenza.draco.modules.devolution.application.input.order_devolution.BulkDeleteOrderDevolutionsUseCase;
import com.essenza.draco.modules.devolution.application.input.order_devolution.CreateOrderDevolutionUseCase;
import com.essenza.draco.modules.devolution.application.input.order_devolution.DeleteOrderDevolutionUseCase;
import com.essenza.draco.modules.devolution.application.input.order_devolution.FindOrderDevolutionByIdUseCase;
import com.essenza.draco.modules.devolution.application.input.order_devolution.FindOrderDevolutionsUseCase;
import com.essenza.draco.modules.devolution.application.input.order_devolution.SearchOrderDevolutionsUseCase;
import com.essenza.draco.modules.devolution.application.input.order_devolution.UpdateOrderDevolutionUseCase;
import com.essenza.draco.modules.devolution.application.input.order_devolution_detail.CreateOrderDevolutionDetailUseCase;
import com.essenza.draco.modules.devolution.application.input.order_devolution_detail.DeleteOrderDevolutionDetailUseCase;
import com.essenza.draco.modules.devolution.application.input.order_devolution_detail.FindOrderDevolutionDetailByIdUseCase;
import com.essenza.draco.modules.devolution.application.input.order_devolution_detail.FindOrderDevolutionDetailsUseCase;
import com.essenza.draco.modules.devolution.application.input.order_devolution_detail.UpdateOrderDevolutionDetailUseCase;
import com.essenza.draco.modules.devolution.application.input.refund_method.CreateRefundMethodUseCase;
import com.essenza.draco.modules.devolution.application.input.refund_method.DeleteRefundMethodUseCase;
import com.essenza.draco.modules.devolution.application.input.refund_method.FindRefundMethodByIdUseCase;
import com.essenza.draco.modules.devolution.application.input.refund_method.FindRefundMethodsUseCase;
import com.essenza.draco.modules.devolution.application.input.refund_method.UpdateRefundMethodUseCase;
import com.essenza.draco.modules.devolution.application.input.return_method.CreateReturnMethodUseCase;
import com.essenza.draco.modules.devolution.application.input.return_method.DeleteReturnMethodUseCase;
import com.essenza.draco.modules.devolution.application.input.return_method.FindReturnMethodByIdUseCase;
import com.essenza.draco.modules.devolution.application.input.return_method.FindReturnMethodsUseCase;
import com.essenza.draco.modules.devolution.application.input.return_method.UpdateReturnMethodUseCase;
import com.essenza.draco.modules.devolution.application.output.repository.EvidenceRepository;
import com.essenza.draco.modules.devolution.application.output.repository.MotiveDevolutionRepository;
import com.essenza.draco.modules.devolution.application.output.repository.OrderDevolutionDetailRepository;
import com.essenza.draco.modules.devolution.application.output.repository.OrderDevolutionRepository;
import com.essenza.draco.modules.devolution.application.output.repository.RefundMethodRepository;
import com.essenza.draco.modules.devolution.application.output.repository.ReturnMethodRepository;
import com.essenza.draco.modules.devolution.application.services.evidence.CreateEvidenceService;
import com.essenza.draco.modules.devolution.application.services.evidence.DeleteEvidenceService;
import com.essenza.draco.modules.devolution.application.services.evidence.FindEvidenceByIdService;
import com.essenza.draco.modules.devolution.application.services.evidence.FindEvidencesService;
import com.essenza.draco.modules.devolution.application.services.evidence.UpdateEvidenceService;
import com.essenza.draco.modules.devolution.application.services.motive_devolution.CreateMotiveDevolutionService;
import com.essenza.draco.modules.devolution.application.services.motive_devolution.DeleteMotiveDevolutionService;
import com.essenza.draco.modules.devolution.application.services.motive_devolution.FindMotiveDevolutionByIdService;
import com.essenza.draco.modules.devolution.application.services.motive_devolution.FindMotiveDevolutionsService;
import com.essenza.draco.modules.devolution.application.services.motive_devolution.UpdateMotiveDevolutionService;
import com.essenza.draco.modules.devolution.application.services.order_devolution.BulkDeleteOrderDevolutionsService;
import com.essenza.draco.modules.devolution.application.services.order_devolution.CreateOrderDevolutionService;
import com.essenza.draco.modules.devolution.application.services.order_devolution.DeleteOrderDevolutionService;
import com.essenza.draco.modules.devolution.application.services.order_devolution.FindOrderDevolutionByIdService;
import com.essenza.draco.modules.devolution.application.services.order_devolution.FindOrderDevolutionsService;
import com.essenza.draco.modules.devolution.application.services.order_devolution.OrderDevolutionSupport;
import com.essenza.draco.modules.devolution.application.services.order_devolution.SearchOrderDevolutionsService;
import com.essenza.draco.modules.devolution.application.services.order_devolution.UpdateOrderDevolutionService;
import com.essenza.draco.modules.devolution.application.services.order_devolution_detail.CreateOrderDevolutionDetailService;
import com.essenza.draco.modules.devolution.application.services.order_devolution_detail.DeleteOrderDevolutionDetailService;
import com.essenza.draco.modules.devolution.application.services.order_devolution_detail.FindOrderDevolutionDetailByIdService;
import com.essenza.draco.modules.devolution.application.services.order_devolution_detail.FindOrderDevolutionDetailsService;
import com.essenza.draco.modules.devolution.application.services.order_devolution_detail.UpdateOrderDevolutionDetailService;
import com.essenza.draco.modules.devolution.application.services.refund_method.CreateRefundMethodService;
import com.essenza.draco.modules.devolution.application.services.refund_method.DeleteRefundMethodService;
import com.essenza.draco.modules.devolution.application.services.refund_method.FindRefundMethodByIdService;
import com.essenza.draco.modules.devolution.application.services.refund_method.FindRefundMethodsService;
import com.essenza.draco.modules.devolution.application.services.refund_method.UpdateRefundMethodService;
import com.essenza.draco.modules.devolution.application.services.return_method.CreateReturnMethodService;
import com.essenza.draco.modules.devolution.application.services.return_method.DeleteReturnMethodService;
import com.essenza.draco.modules.devolution.application.services.return_method.FindReturnMethodByIdService;
import com.essenza.draco.modules.devolution.application.services.return_method.FindReturnMethodsService;
import com.essenza.draco.modules.devolution.application.services.return_method.UpdateReturnMethodService;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

class DevolutionWiringTest {

    private AnnotationConfigApplicationContext context;

    @BeforeEach
    void setUp() {
        context = new AnnotationConfigApplicationContext();
        context.registerBean(EvidenceRepository.class, () -> mock(EvidenceRepository.class));
        context.registerBean(MotiveDevolutionRepository.class, () -> mock(MotiveDevolutionRepository.class));
        context.registerBean(OrderDevolutionRepository.class, () -> mock(OrderDevolutionRepository.class));
        context.registerBean(OrderDevolutionDetailRepository.class, () -> mock(OrderDevolutionDetailRepository.class));
        context.registerBean(RefundMethodRepository.class, () -> mock(RefundMethodRepository.class));
        context.registerBean(ReturnMethodRepository.class, () -> mock(ReturnMethodRepository.class));
        context.registerBean(FindReturnableUseCase.class, () -> mock(FindReturnableUseCase.class));
        context.registerBean(GetReturnUseCase.class, () -> mock(GetReturnUseCase.class));
        context.registerBean(EditReturnUseCase.class, () -> mock(EditReturnUseCase.class));
        context.registerBean(AddReturnLineUseCase.class, () -> mock(AddReturnLineUseCase.class));
        context.registerBean(ChangeReturnLineUseCase.class, () -> mock(ChangeReturnLineUseCase.class));
        context.registerBean(RemoveReturnLineUseCase.class, () -> mock(RemoveReturnLineUseCase.class));
        context.register(OrderDevolutionSupport.class,
                CreateEvidenceService.class, UpdateEvidenceService.class, DeleteEvidenceService.class,
                FindEvidenceByIdService.class, FindEvidencesService.class,
                CreateMotiveDevolutionService.class, UpdateMotiveDevolutionService.class, DeleteMotiveDevolutionService.class,
                FindMotiveDevolutionByIdService.class, FindMotiveDevolutionsService.class,
                CreateOrderDevolutionService.class, UpdateOrderDevolutionService.class, DeleteOrderDevolutionService.class,
                FindOrderDevolutionByIdService.class, FindOrderDevolutionsService.class,
                SearchOrderDevolutionsService.class, BulkDeleteOrderDevolutionsService.class,
                CreateOrderDevolutionDetailService.class, UpdateOrderDevolutionDetailService.class,
                DeleteOrderDevolutionDetailService.class, FindOrderDevolutionDetailByIdService.class,
                FindOrderDevolutionDetailsService.class,
                CreateRefundMethodService.class, UpdateRefundMethodService.class, DeleteRefundMethodService.class,
                FindRefundMethodByIdService.class, FindRefundMethodsService.class,
                CreateReturnMethodService.class, UpdateReturnMethodService.class, DeleteReturnMethodService.class,
                FindReturnMethodByIdService.class, FindReturnMethodsService.class);
        context.refresh();
    }

    @AfterEach
    void close() {
        context.close();
    }

    @Test
    void cadaPuertoTieneUnaSolaImplementacion() {
        for (Class<?> port : List.of(
                CreateEvidenceUseCase.class, UpdateEvidenceUseCase.class, DeleteEvidenceUseCase.class,
                FindEvidenceByIdUseCase.class, FindEvidencesUseCase.class,
                CreateMotiveDevolutionUseCase.class, UpdateMotiveDevolutionUseCase.class, DeleteMotiveDevolutionUseCase.class,
                FindMotiveDevolutionByIdUseCase.class, FindMotiveDevolutionsUseCase.class,
                CreateOrderDevolutionUseCase.class, UpdateOrderDevolutionUseCase.class, DeleteOrderDevolutionUseCase.class,
                FindOrderDevolutionByIdUseCase.class, FindOrderDevolutionsUseCase.class,
                SearchOrderDevolutionsUseCase.class, BulkDeleteOrderDevolutionsUseCase.class,
                CreateOrderDevolutionDetailUseCase.class, UpdateOrderDevolutionDetailUseCase.class,
                DeleteOrderDevolutionDetailUseCase.class, FindOrderDevolutionDetailByIdUseCase.class,
                FindOrderDevolutionDetailsUseCase.class,
                CreateRefundMethodUseCase.class, UpdateRefundMethodUseCase.class, DeleteRefundMethodUseCase.class,
                FindRefundMethodByIdUseCase.class, FindRefundMethodsUseCase.class,
                CreateReturnMethodUseCase.class, UpdateReturnMethodUseCase.class, DeleteReturnMethodUseCase.class,
                FindReturnMethodByIdUseCase.class, FindReturnMethodsUseCase.class)) {
            assertThat(context.getBeansOfType(port)).as(port.getSimpleName()).hasSize(1);
        }
    }

    @Test
    void laReglaDeBorradoEstaEnUnSoloLugar() {
        assertThat(context.getBean(OrderDevolutionSupport.class)).isNotNull();
        assertThat(context.getBean(DeleteOrderDevolutionUseCase.class)).isInstanceOf(DeleteOrderDevolutionService.class);
        assertThat(context.getBean(BulkDeleteOrderDevolutionsUseCase.class)).isInstanceOf(BulkDeleteOrderDevolutionsService.class);
    }
}
