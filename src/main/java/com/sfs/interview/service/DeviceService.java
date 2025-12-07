package com.sfs.interview.service;

import com.sfs.interview.dto.DeviceDto;
import com.sfs.interview.model.Device;
import com.sfs.interview.repo.DeviceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public interface DeviceService {

    DeviceDto findOrCreateByDeviceId(String deviceId);

    DeviceDto save(DeviceDto d);

    Integer getRequiredOperators(Long deviceId);
}
