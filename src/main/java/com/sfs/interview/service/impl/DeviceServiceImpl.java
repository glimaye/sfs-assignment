package com.sfs.interview.service.impl;

import com.sfs.interview.dto.DeviceDto;
import com.sfs.interview.dto.DeviceEvent;
import com.sfs.interview.mapper.DeviceMapper;
import com.sfs.interview.model.Device;
import com.sfs.interview.repo.DeviceRepository;
import com.sfs.interview.service.DeviceService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class DeviceServiceImpl implements DeviceService {

    private final DeviceRepository deviceRepository;
    private final WebClient webClient = WebClient.create();

    public DeviceServiceImpl(DeviceRepository deviceRepository){
        this.deviceRepository = deviceRepository;
    }


    @Transactional
    public void findOrCreateFromEvent(DeviceEvent event) {

        deviceRepository.findByDeviceId(event.getDeviceId())
                .orElseGet(() -> deviceRepository.save(
                        Device.builder()
                                .deviceId(event.getDeviceId())
                                .type(event.getType())
                                .plantId(String.valueOf(event.getPlantId()))
                                .requiredOperators(event.getRequiredOperators())
                                .build()
                ));
    }

    @Override
    public DeviceDto save(DeviceDto d) {
        Device entity = DeviceMapper.toEntity(d);
        Device saved = deviceRepository.save(entity);
        return DeviceMapper.toDTO(saved);
    }

    @Override
    public Integer getRequiredOperators(Long deviceId) {
        Device device = deviceRepository.findByDeviceId(String.valueOf(deviceId))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT,"Device not found"));
        return device.getRequiredOperators();
    }

    @Override
    public List<DeviceDto> findAll() {
        return deviceRepository.findAll()
                .stream()
                .map(DeviceMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public Flux<ServerSentEvent<DeviceEvent>> streamDeviceEvents(String deviceId) {
        String EXTERNAL_SSE = "https://mock-api.assessment.sfsdm.org/events/" + deviceId;

        // Auto-create device
        return webClient.get()
                .uri(EXTERNAL_SSE)
                .accept(MediaType.TEXT_EVENT_STREAM)
                .retrieve()
                .bodyToFlux(DeviceEvent.class)
                .doOnNext(this::findOrCreateFromEvent)
                .map(event ->
                        ServerSentEvent.<DeviceEvent>builder()
                                .id(event.getDeviceId())
                                .event("status")
                                .data(event)
                                .build()
                );
    }

}
