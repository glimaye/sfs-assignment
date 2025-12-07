package com.sfs.interview.controller;

import com.sfs.interview.dto.DeviceDto;
import com.sfs.interview.model.Device;
import com.sfs.interview.repo.DeviceRepository;
import com.sfs.interview.service.DeviceService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.MonoSink;

@RestController
@RequestMapping("/api/devices")
public class DeviceController {
    private final DeviceRepository repo;
    private final DeviceService deviceService;
    private final WebClient webClient = WebClient.create("https://mock-api.assessment.sfsdm.org");

    public DeviceController(DeviceRepository repo, DeviceService deviceService){
        this.repo = repo; this.deviceService = deviceService;
    }

    @GetMapping
    public ResponseEntity<?> list(){ return ResponseEntity.ok(repo.findAll()); }

    @PostMapping
    public ResponseEntity<DeviceDto> create(@RequestBody DeviceDto d)
    {
        return ResponseEntity.ok(deviceService.save(d));
    }

    // SSE proxy endpoint: /api/devices/{deviceId}/events
    @GetMapping(value = "/events/{deviceId}", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ServerSentEvent<String>> proxyEvents(@PathVariable ("deviceId") String deviceId){
        // auto-create device if needed
        deviceService.findOrCreateByDeviceId(deviceId);
        return webClient.get()
                .uri(uriBuilder -> uriBuilder.path("/events/{deviceId}").build(deviceId))
                .retrieve()
                .bodyToFlux(String.class)
                .map(payload -> ServerSentEvent.builder(payload).build());
    }
}
