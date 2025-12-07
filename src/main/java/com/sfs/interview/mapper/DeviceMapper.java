package com.sfs.interview.mapper;

import com.sfs.interview.dto.DeviceDto;
import com.sfs.interview.model.Device;

public class DeviceMapper {

    public static DeviceDto toDTO(Device d) {
        if (d == null) return null;

        return new DeviceDto(
                d.getId(),
                d.getDeviceId(),
                d.getType(),
                d.getPlantId() != null ? d.getPlantId() : null,
                d.getRequiredOperators()
        );
    }

    public static Device toEntity(DeviceDto dto) {
        if (dto == null) return null;

        Device device = new Device();
        device.setId(dto.getId());
        device.setDeviceId(dto.getDeviceId());
        device.setType(dto.getType());
        device.setPlantId(dto.getPlantId());
        device.setRequiredOperators(dto.getRequiredOperators());
        return device;
    }
}
