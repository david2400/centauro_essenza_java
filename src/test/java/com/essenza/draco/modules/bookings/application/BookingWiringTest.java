package com.essenza.draco.modules.bookings.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

import com.essenza.draco.modules.bookings.application.input.lifecycle.ConfirmOrderBookingsUseCase;
import com.essenza.draco.modules.bookings.application.input.lifecycle.RemindDueBookingsUseCase;
import com.essenza.draco.modules.bookings.application.input.panel.ChangeBookingStatusUseCase;
import com.essenza.draco.modules.bookings.application.input.panel.FindBookingAgendaUseCase;
import com.essenza.draco.modules.bookings.application.input.panel.FindServiceSetupUseCase;
import com.essenza.draco.modules.bookings.application.input.panel.RescheduleBookingUseCase;
import com.essenza.draco.modules.bookings.application.input.panel.SaveServiceSetupUseCase;
import com.essenza.draco.modules.bookings.application.input.storefront.BookAppointmentUseCase;
import com.essenza.draco.modules.bookings.application.input.storefront.CheckServiceAvailabilityUseCase;
import com.essenza.draco.modules.bookings.application.input.storefront.FindOrderBookingsUseCase;
import com.essenza.draco.modules.bookings.application.input.storefront.ViewServiceBookingUseCase;
import com.essenza.draco.modules.bookings.application.output.repository.BookingStore;
import com.essenza.draco.modules.bookings.application.output.repository.ServiceCatalogStore;
import com.essenza.draco.modules.bookings.application.services.lifecycle.ConfirmOrderBookingsService;
import com.essenza.draco.modules.bookings.application.services.lifecycle.RemindDueBookingsService;
import com.essenza.draco.modules.bookings.application.services.panel.BookingPanelSupport;
import com.essenza.draco.modules.bookings.application.services.panel.ChangeBookingStatusService;
import com.essenza.draco.modules.bookings.application.services.panel.FindBookingAgendaService;
import com.essenza.draco.modules.bookings.application.services.panel.FindServiceSetupService;
import com.essenza.draco.modules.bookings.application.services.panel.RescheduleBookingService;
import com.essenza.draco.modules.bookings.application.services.panel.SaveServiceSetupService;
import com.essenza.draco.modules.bookings.application.services.storefront.BookAppointmentService;
import com.essenza.draco.modules.bookings.application.services.storefront.CheckServiceAvailabilityService;
import com.essenza.draco.modules.bookings.application.services.storefront.FindOrderBookingsService;
import com.essenza.draco.modules.bookings.application.services.storefront.StorefrontBookingSupport;
import com.essenza.draco.modules.bookings.application.services.storefront.ViewServiceBookingService;
import com.essenza.draco.modules.bookings.infrastructure.inbound.events.BookingPaymentListener;
import com.essenza.draco.modules.bookings.infrastructure.inbound.rest.BookingPanelController;
import com.essenza.draco.modules.bookings.infrastructure.inbound.rest.StorefrontBookingController;
import com.essenza.draco.modules.bookings.infrastructure.inbound.scheduling.BookingReminderJob;
import com.essenza.draco.shared.common.sales.BookingNotices;
import com.essenza.draco.shared.common.sales.StorefrontCheckout;
import com.essenza.draco.shared.security.ActorProvider;
import java.lang.reflect.Modifier;
import java.time.Duration;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.annotation.EnableTransactionManagement;

class BookingWiringTest {

    private AnnotationConfigApplicationContext context;

    @Configuration
    @EnableTransactionManagement(proxyTargetClass = true)
    static class Config {
    }

    @BeforeEach
    void setUp() {
        ServiceCatalogStore catalog = mock(ServiceCatalogStore.class);
        BookingStore bookings = mock(BookingStore.class);
        BookingNotices hooks = mock(BookingNotices.class);
        context = new AnnotationConfigApplicationContext();
        context.registerBean(ServiceCatalogStore.class, () -> catalog);
        context.registerBean(BookingStore.class, () -> bookings);
        context.registerBean(BookingNotices.class, () -> hooks);
        context.registerBean(ActorProvider.class, () -> mock(ActorProvider.class));
        context.registerBean(StorefrontCheckout.class, () -> mock(StorefrontCheckout.class));
        context.registerBean(StorefrontBookingSupport.class, () -> new StorefrontBookingSupport(catalog,
                java.time.Clock.systemUTC(), java.time.ZoneId.of("America/Bogota"), Duration.ofMinutes(30)));
        context.registerBean(BookingPanelSupport.class, () -> new BookingPanelSupport(catalog,
                mock(ActorProvider.class), java.time.Clock.systemUTC(), Duration.ofMinutes(30)));
        context.registerBean(RemindDueBookingsService.class, () -> new RemindDueBookingsService(bookings, hooks, Duration.ofHours(24)));
        context.register(Config.class, ViewServiceBookingService.class,
                CheckServiceAvailabilityService.class, BookAppointmentService.class, FindOrderBookingsService.class,
                FindServiceSetupService.class, SaveServiceSetupService.class,
                FindBookingAgendaService.class, ChangeBookingStatusService.class, RescheduleBookingService.class,
                ConfirmOrderBookingsService.class);
        context.refresh();
    }

    @AfterEach
    void close() {
        context.close();
    }

    @Test
    void cadaPuertoTieneUnaSolaImplementacion() {
        for (Class<?> port : List.of(ViewServiceBookingUseCase.class, CheckServiceAvailabilityUseCase.class,
                BookAppointmentUseCase.class, FindOrderBookingsUseCase.class, FindServiceSetupUseCase.class,
                SaveServiceSetupUseCase.class, FindBookingAgendaUseCase.class, ChangeBookingStatusUseCase.class,
                RescheduleBookingUseCase.class, ConfirmOrderBookingsUseCase.class, RemindDueBookingsUseCase.class)) {
            assertThat(context.getBeansOfType(port)).as(port.getSimpleName()).hasSize(1);
        }
    }

    @Test
    void controladoresListenerYJobSoloDependenDeInterfacesDeEntrada() {
        for (Class<?> type : List.of(BookingPanelController.class, StorefrontBookingController.class,
                BookingPaymentListener.class, BookingReminderJob.class)) {
            for (var field : type.getDeclaredFields()) {
                if (!field.getType().getPackageName().startsWith("com.essenza.draco.modules.bookings")) {
                    continue;
                }
                assertThat(field.getType().isInterface()).as(type.getSimpleName() + "." + field.getName()).isTrue();
                assertThat(field.getType().getPackageName()).contains(".application.input");
            }
        }
    }

    @Test
    void lasOperacionesConservanSuAtributoTransaccional() {
        var source = new org.springframework.transaction.annotation.AnnotationTransactionAttributeSource();
        for (Class<?> type : List.of(ViewServiceBookingService.class, CheckServiceAvailabilityService.class,
                FindOrderBookingsService.class, FindServiceSetupService.class, FindBookingAgendaService.class)) {
            for (var method : type.getDeclaredMethods()) {
                if (!Modifier.isPublic(method.getModifiers())) {
                    continue;
                }
                var attribute = source.getTransactionAttribute(method, type);
                assertThat(attribute).as(type.getSimpleName() + "." + method.getName()).isNotNull();
                assertThat(attribute.isReadOnly()).as(type.getSimpleName()).isTrue();
            }
        }
        for (Class<?> type : List.of(BookAppointmentService.class, SaveServiceSetupService.class,
                ChangeBookingStatusService.class, RescheduleBookingService.class, ConfirmOrderBookingsService.class,
                RemindDueBookingsService.class)) {
            for (var method : type.getDeclaredMethods()) {
                if (!Modifier.isPublic(method.getModifiers())) {
                    continue;
                }
                var attribute = source.getTransactionAttribute(method, type);
                assertThat(attribute).as(type.getSimpleName() + "." + method.getName()).isNotNull();
                assertThat(attribute.isReadOnly()).as(type.getSimpleName()).isFalse();
            }
        }
    }
}
