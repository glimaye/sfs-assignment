package com.sfs.interview.service;

import com.sfs.interview.dto.DeviceDto;
import com.sfs.interview.dto.DeviceEvent;
import com.sfs.interview.model.Device;
import com.sfs.interview.repo.DeviceRepository;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;

import java.util.List;

@Service
public interface DeviceService {


    DeviceDto save(DeviceDto d);

    Integer getRequiredOperators(Long deviceId);


    List<DeviceDto> findAll();

    Flux<ServerSentEvent<DeviceEvent>> streamDeviceEvents(String deviceId);
}
