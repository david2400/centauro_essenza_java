package com.essenza.draco.modules.inventory.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.math.BigDecimal;
import java.util.*;
import com.essenza.draco.modules.inventory.application.dto.purchase.PurchaseOrderDtos.*;
import com.essenza.draco.modules.inventory.application.input.purchase.*;
import com.essenza.draco.modules.inventory.infrastructure.inbound.rest.PurchaseOrderController;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class PurchaseOrderControllerTest {
    private final Map<Class<?>, Object> ports = new LinkedHashMap<>();
    private MockMvc mvc;
    private final OrderDetailDto detail = new OrderDetailDto(null, "COP", null, null, null, null, 4, "Compras",
            List.of(), List.of(), List.of(), List.of());
    private static final String BASE = "/inventory/purchase-orders";

    @BeforeEach
    void setUp() throws Exception {
        var constructor = PurchaseOrderController.class.getConstructors()[0];
        var types = constructor.getParameterTypes();
        Object[] args = new Object[types.length];
        for (int i = 0; i < types.length; i++) {
            args[i] = mock(types[i]);
            ports.put(types[i], args[i]);
        }
        mvc = MockMvcBuilders.standaloneSetup(constructor.newInstance(args)).build();
    }

    @Test
    void crearConserva201YLaSolicitud() throws Exception {
        when(port(CreatePurchaseOrderUseCase.class).create(any())).thenReturn(detail);
        mvc.perform(post(BASE).contentType(MediaType.APPLICATION_JSON)
                .content("{\"supplierId\":2,\"warehouseId\":3,\"lines\":[{\"skuId\":11,\"quantity\":10}]}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.currency").value("COP"));
        var request = ArgumentCaptor.forClass(SaveOrderRequest.class);
        verify(port(CreatePurchaseOrderUseCase.class)).create(request.capture());
        assertThat(request.getValue().supplierId()).isEqualTo(2L);
        assertThat(request.getValue().lines().getFirst().quantity()).isEqualTo(10);
    }

    @Test
    void editarConserva200IdYVersion() throws Exception {
        when(port(UpdatePurchaseOrderUseCase.class).update(eq(1L), any())).thenReturn(detail);
        mvc.perform(put(BASE + "/1").contentType(MediaType.APPLICATION_JSON).content("{\"lockVersion\":4}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.currency").value("COP"));
        var request = ArgumentCaptor.forClass(SaveOrderRequest.class);
        verify(port(UpdatePurchaseOrderUseCase.class)).update(eq(1L), request.capture());
        assertThat(request.getValue().lockVersion()).isEqualTo(4);
    }

    @ParameterizedTest
    @ValueSource(strings = {"send", "cancel", "close", "receipts"})
    void accionesMantienenRutas200YCasoDeUso(String action) throws Exception {
        switch (action) {
            case "send" -> when(port(SendPurchaseOrderUseCase.class).send(eq(1L), any())).thenReturn(detail);
            case "cancel" -> when(port(CancelPurchaseOrderUseCase.class).cancel(eq(1L), any())).thenReturn(detail);
            case "close" -> when(port(ClosePurchaseOrderUseCase.class).close(eq(1L), any())).thenReturn(detail);
            case "receipts" -> when(port(ReceivePurchaseOrderUseCase.class).receive(eq(1L), any())).thenReturn(detail);
            default -> throw new IllegalArgumentException(action);
        }
        mvc.perform(post(BASE + "/1/" + action).contentType(MediaType.APPLICATION_JSON)
                .content(action.equals("receipts") ? "{\"lockVersion\":4}" : "{\"reason\":\"motivo\",\"lockVersion\":4}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.currency").value("COP"));
        switch (action) {
            case "send" -> verify(port(SendPurchaseOrderUseCase.class)).send(1L, new StatusRequest("motivo", 4));
            case "cancel" -> verify(port(CancelPurchaseOrderUseCase.class)).cancel(1L, new StatusRequest("motivo", 4));
            case "close" -> verify(port(ClosePurchaseOrderUseCase.class)).close(1L, new StatusRequest("motivo", 4));
            case "receipts" -> verify(port(ReceivePurchaseOrderUseCase.class)).receive(1L, new ReceiveRequest(null, null, null, 4));
            default -> throw new IllegalArgumentException(action);
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"/stats", "/options", "/suppliers/2/products", "/suggestions", "/1", "/search"})
    void consultasMantienenRutasYDelegacion(String route) throws Exception {
        switch (route) {
            case "/stats" -> when(port(GetPurchaseOrderStatsUseCase.class).stats()).thenReturn(new StatsDto(0, 0, 0, 0, 0, BigDecimal.ZERO));
            case "/options" -> {
                when(port(FindPurchaseSuppliersUseCase.class).supplierOptions()).thenReturn(List.of());
                when(port(FindPurchaseWarehousesUseCase.class).warehouseOptions()).thenReturn(List.of());
            }
            case "/suppliers/2/products" -> when(port(FindPurchaseSupplierProductsUseCase.class).supplierProducts(2L)).thenReturn(List.of());
            case "/suggestions" -> when(port(SuggestPurchaseOrdersUseCase.class).suggestions(null))
                    .thenReturn(new SuggestionsDto(0, 0, false, List.of(), List.of()));
            case "/1" -> when(port(FindPurchaseOrderByIdUseCase.class).get(1L)).thenReturn(detail);
            case "/search" -> when(port(SearchPurchaseOrdersUseCase.class).search(isNull(), isNull(), isNull(), any()))
                    .thenAnswer(inv -> Page.empty(inv.getArgument(3, Pageable.class)));
            default -> throw new IllegalArgumentException(route);
        }
        mvc.perform(get(BASE + route)).andExpect(status().isOk());
        switch (route) {
            case "/stats" -> verify(port(GetPurchaseOrderStatsUseCase.class)).stats();
            case "/options" -> {
                verify(port(FindPurchaseSuppliersUseCase.class)).supplierOptions();
                verify(port(FindPurchaseWarehousesUseCase.class)).warehouseOptions();
            }
            case "/suppliers/2/products" -> verify(port(FindPurchaseSupplierProductsUseCase.class)).supplierProducts(2L);
            case "/suggestions" -> verify(port(SuggestPurchaseOrdersUseCase.class)).suggestions(null);
            case "/1" -> verify(port(FindPurchaseOrderByIdUseCase.class)).get(1L);
            case "/search" -> verify(port(SearchPurchaseOrdersUseCase.class)).search(isNull(), isNull(), isNull(), any());
            default -> throw new IllegalArgumentException(route);
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "/1/send", "/1/cancel", "/1/close", "/1/receipts"})
    void cuerpoObligatorioConserva400(String route) throws Exception {
        mvc.perform(post(BASE + route).contentType(MediaType.APPLICATION_JSON)).andExpect(status().isBadRequest());
        verifyNoInteractions(ports.values().toArray());
    }

    @Test
    void filtrosYOrdenPaginadoMantienenLaListaBlanca() throws Exception {
        when(port(SearchPurchaseOrdersUseCase.class).search(any(), any(), any(), any()))
                .thenAnswer(inv -> Page.empty(inv.getArgument(3, Pageable.class)));
        mvc.perform(get(BASE + "/search").param("status", "OPEN").param("supplierId", "2").param("q", "texto")
                .param("page", "2").param("size", "5").param("sort", "total,asc;unknown,desc"))
                .andExpect(status().isOk());
        var pageable = ArgumentCaptor.forClass(Pageable.class);
        verify(port(SearchPurchaseOrdersUseCase.class)).search(eq("OPEN"), eq(2L), eq("texto"), pageable.capture());
        assertThat(pageable.getValue().getPageNumber()).isEqualTo(2);
        assertThat(pageable.getValue().getPageSize()).isEqualTo(5);
        assertThat(pageable.getValue().getSort().getOrderFor("total").isAscending()).isTrue();
        assertThat(pageable.getValue().getSort().getOrderFor("unknown")).isNull();
    }

    private <T> T port(Class<T> type) {
        return type.cast(ports.get(type));
    }
}
