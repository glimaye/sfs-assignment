package com.sfs.interview.service.impl;

import com.sfs.interview.dto.DeviceDto;
import com.sfs.interview.mapper.DeviceMapper;
import com.sfs.interview.mapper.EmployeeMapper;
import com.sfs.interview.model.Device;
import com.sfs.interview.model.Employee;
import com.sfs.interview.repo.DeviceRepository;
import com.sfs.interview.service.DeviceService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class DeviceServiceImpl implements DeviceService {

    private final DeviceRepository deviceRepository;

    public DeviceServiceImpl(DeviceRepository deviceRepository){
        this.deviceRepository = deviceRepository;
    }

    @Override
    @Transactional
    public DeviceDto findOrCreateByDeviceId(String deviceId) {

        Device device = deviceRepository.findByDeviceId(deviceId)
                .orElseGet(() -> deviceRepository.save(
                        Device.builder()
                                .deviceId(deviceId)
                                .type("Type-A")
                                .plantId(null)
                                .requiredOperators(1)
                                .build()
                ));

        return DeviceMapper.toDTO(device);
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
                .orElseThrow(() -> new IllegalArgumentException("Device not found"));
        return device.getRequiredOperators();
    }
}
