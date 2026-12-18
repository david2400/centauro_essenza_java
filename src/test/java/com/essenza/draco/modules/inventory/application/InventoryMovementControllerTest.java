package com.essenza.draco.modules.inventory.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.essenza.draco.modules.inventory.application.dto.InventoryMovementDto;
import com.essenza.draco.modules.inventory.application.input.movement.FindInventoryMovementsUseCase;
import com.essenza.draco.modules.inventory.application.input.movement.RegisterEntryUseCase;
import com.essenza.draco.modules.inventory.application.input.movement.RegisterExitUseCase;
import com.essenza.draco.modules.inventory.application.input.movement.RegisterTransferUseCase;
import com.essenza.draco.modules.inventory.infrastructure.inbound.rest.InventoryMovementController;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class InventoryMovementControllerTest {

    private final RegisterEntryUseCase entry = mock(RegisterEntryUseCase.class);
    private final RegisterExitUseCase exit = mock(RegisterExitUseCase.class);
    private final RegisterTransferUseCase transfer = mock(RegisterTransferUseCase.class);
    private final FindInventoryMovementsUseCase list = mock(FindInventoryMovementsUseCase.class);
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.standaloneSetup(new InventoryMovementController(entry, exit, transfer, list))
                .setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver()).build();
    }

    @ParameterizedTest
    @ValueSource(strings = {"entry", "exit", "transfer"})
    void rutasDeEscrituraConservan201YDeleganEnSuPuerto(String operation) throws Exception {
        var response = new InventoryMovementDto();
        response.setId(1L);
        switch (operation) {
            case "entry" -> when(entry.registerEntry(any())).thenReturn(response);
            case "exit" -> when(exit.registerExit(any())).thenReturn(response);
            case "transfer" -> when(transfer.registerTransfer(any())).thenReturn(response);
            default -> throw new IllegalArgumentException(operation);
        }
        mvc.perform(post("/inventory/stock/movements/" + operation).contentType(MediaType.APPLICATION_JSON)
                .content("{\"productId\":3,\"fromWarehouseId\":1,\"toWarehouseId\":2,\"type\":\"ENTRY\",\"quantity\":4}"))
                .andExpect(status().isCreated());

        var argument = ArgumentCaptor.forClass(InventoryMovementDto.class);
        switch (operation) {
            case "entry" -> { verify(entry).registerEntry(argument.capture()); verifyNoInteractions(exit, transfer, list); }
            case "exit" -> { verify(exit).registerExit(argument.capture()); verifyNoInteractions(entry, transfer, list); }
            case "transfer" -> { verify(transfer).registerTransfer(argument.capture()); verifyNoInteractions(entry, exit, list); }
            default -> throw new IllegalArgumentException(operation);
        }
        assertThat(argument.getValue().getQuantity()).isEqualTo(4);
        assertThat(argument.getValue().getProductId()).isEqualTo(3L);
    }

    @ParameterizedTest
    @ValueSource(strings = {"entry", "exit", "transfer"})
    void cantidadInvalidaConserva400SinInvocarServicios(String operation) throws Exception {
        mvc.perform(post("/inventory/stock/movements/" + operation).contentType(MediaType.APPLICATION_JSON)
                .content("{\"type\":\"ENTRY\",\"quantity\":0}"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(entry, exit, transfer, list);
    }

    @Test
    void listadoConserva200YLosParametrosDePagina() throws Exception {
        when(list.list(any())).thenAnswer(inv -> Page.empty(inv.getArgument(0, Pageable.class)));

        mvc.perform(get("/inventory/stock/movements").param("page", "1").param("size", "5"))
                .andExpect(status().isOk());

        var argument = ArgumentCaptor.forClass(Pageable.class);
        verify(list).list(argument.capture());
        assertThat(argument.getValue().getPageNumber()).isEqualTo(1);
        assertThat(argument.getValue().getPageSize()).isEqualTo(5);
        verifyNoInteractions(entry, exit, transfer);
    }
}
