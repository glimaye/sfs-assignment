package com.sfs.interview.service.impl;

import com.sfs.interview.dto.DeviceDto;
import com.sfs.interview.dto.DeviceEvent;
import com.sfs.interview.mapper.DeviceMapper;
import com.sfs.interview.model.Device;
import com.sfs.interview.repo.DeviceRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Flux;
import reactor.test.StepVerifier;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DeviceServiceImplTest {

    @Mock
    private DeviceRepository deviceRepository;

    @Mock
    private WebClient webClient;

    @InjectMocks
    private DeviceServiceImpl deviceService;

    private DeviceEvent event;

    @BeforeEach
    void setup() {
        // Sample event used in multiple tests
        event = new DeviceEvent();
        event.setDeviceId("DEV-100");
        event.setType("Scanner");
        event.setPlantId(1L);
        event.setRequiredOperators(2);
    }

    // ---------------------------------------------------------
    // TEST 1 — findOrCreateFromEvent (Device auto create)
    // ---------------------------------------------------------
    @Test
    void testFindOrCreateFromEvent_NewDeviceCreated() {

        when(deviceRepository.findByDeviceId("DEV-100"))
                .thenReturn(Optional.empty());

        when(deviceRepository.save(any(Device.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        deviceService.findOrCreateFromEvent(event);

        verify(deviceRepository).save(argThat(device ->
                device.getDeviceId().equals("DEV-100") &&
                        device.getType().equals("Scanner") &&
                        device.getPlantId().equals("1") &&
                        device.getRequiredOperators() == 2
        ));
    }

    @Test
    void testFindOrCreateFromEvent_DeviceAlreadyExists_NoSave() {

        Device existing = Device.builder()
                .deviceId("DEV-100")
                .type("OldType")
                .build();

        when(deviceRepository.findByDeviceId("DEV-100"))
                .thenReturn(Optional.of(existing));

        deviceService.findOrCreateFromEvent(event);

        verify(deviceRepository, never()).save(any());
    }

    // ---------------------------------------------------------
    // TEST 2 — getRequiredOperators
    // ---------------------------------------------------------
    @Test
    void testGetRequiredOperators_DeviceExists() {
        // Arrange
        Device device = Device.builder()
                .id(2000L)
                .deviceId("D2000")
                .requiredOperators(4)
                .build();

        when(deviceRepository.findById(2000L)).thenReturn(Optional.of(device));

        // Act
        Integer operators = deviceService.getRequiredOperators(2000L);

        // Assert
        assertNotNull(operators);
        assertEquals(4, operators);
        verify(deviceRepository, times(1)).findById(2000L);
    }

    @Test
    void testGetRequiredOperators_DeviceNotFound() {
        // Arrange
        when(deviceRepository.findById(2000L)).thenReturn(Optional.empty());

        // Act & Assert
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () ->
                deviceService.getRequiredOperators(2000L));

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        assertEquals("Device not found", exception.getReason());
        verify(deviceRepository, times(1)).findById(2000L);
    }


    // ---------------------------------------------------------
    // TEST 3 — save()
    // ---------------------------------------------------------
    @Test
    void testSave() {

        DeviceDto dto = new DeviceDto();
        dto.setDeviceId("DEV-300");
        dto.setType("Scanner");
        dto.setPlantId("1");
        dto.setRequiredOperators(2);

        Device mappedEntity = DeviceMapper.toEntity(dto);

        when(deviceRepository.save(any(Device.class)))
                .thenReturn(mappedEntity);

        DeviceDto result = deviceService.save(dto);

        assertEquals("DEV-300", result.getDeviceId());
        assertEquals("Scanner", result.getType());
        assertEquals("1", result.getPlantId());
        assertEquals(2, result.getRequiredOperators());
    }

    // ---------------------------------------------------------
    // TEST 4 — findAll()
    // ---------------------------------------------------------
    @Test
    void testFindAll() {

        Device d1 = Device.builder().deviceId("A").type("T1").plantId("1").build();
        Device d2 = Device.builder().deviceId("B").type("T2").plantId("2").build();

        when(deviceRepository.findAll()).thenReturn(List.of(d1, d2));

        List<DeviceDto> list = deviceService.findAll();

        assertEquals(2, list.size());
        assertEquals("A", list.get(0).getDeviceId());
        assertEquals("B", list.get(1).getDeviceId());
    }

    // ---------------------------------------------------------
    // TEST 5 — streamDeviceEvents()  (SSE Proxy)
    // ---------------------------------------------------------
    @Test
    void testStreamDeviceEvents() throws NoSuchFieldException, IllegalAccessException {

        // create a mock WebClient
        WebClient.RequestHeadersUriSpec uriSpec = mock(WebClient.RequestHeadersUriSpec.class);
        WebClient.RequestHeadersSpec headersSpec = mock(WebClient.RequestHeadersSpec.class);
        WebClient.ResponseSpec responseSpec = mock(WebClient.ResponseSpec.class);

        // manually inject WebClient (reflection hack)
        var field = DeviceServiceImpl.class.getDeclaredField("webClient");
        field.setAccessible(true);
        field.set(deviceService, webClient);

        when(webClient.get()).thenReturn(uriSpec);
        when(uriSpec.uri(anyString())).thenReturn(headersSpec);
        when(headersSpec.accept(MediaType.TEXT_EVENT_STREAM)).thenReturn(headersSpec);
        when(headersSpec.retrieve()).thenReturn(responseSpec);

        // Mock event stream
        when(responseSpec.bodyToFlux(DeviceEvent.class))
                .thenReturn(Flux.just(event));

        // Mock repository save call
        when(deviceRepository.findByDeviceId("DEV-100")).thenReturn(Optional.empty());
        when(deviceRepository.save(any(Device.class))).thenAnswer(inv -> inv.getArgument(0));

        Flux<ServerSentEvent<DeviceEvent>> flux = deviceService.streamDeviceEvents("DEV-100");

        StepVerifier.create(flux)
                .assertNext(sse -> {
                    assertEquals("DEV-100", sse.id());
                    assertEquals("status", sse.event());
                    assertEquals("DEV-100", sse.data().getDeviceId());
                })
                .thenCancel()
                .verify();
    }
}
