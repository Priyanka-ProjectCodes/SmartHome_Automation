package com.smarthome.backendautomation.device;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/devices")
@RequiredArgsConstructor
public class DeviceController {

    private final DeviceService deviceService;

    /**
     * Create a new device
     */
    @PostMapping
    public ResponseEntity<DeviceDto> createDevice(@RequestBody  DeviceCreateRequestDto dto) {
        DeviceDto created = deviceService.createDevice(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /**
     * Get device by ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<DeviceDto> getDevice(@PathVariable Long id) {
        return ResponseEntity.ok(deviceService.getDevice(id));
    }

    /**
     * List all devices
     */
    @GetMapping
    public ResponseEntity<List<DeviceDto>> getAllDevices() {
        System.out.println("Device Controller");
        return ResponseEntity.ok(deviceService.getAllDevices());

    }

    /**
     * Update device details (name, type)
     */
    @PutMapping("/{id}")
    public ResponseEntity<DeviceDto> updateDevice(
            @PathVariable Long id,
            @RequestBody DeviceCreateRequestDto dto
    ) {
        return ResponseEntity.ok(deviceService.updateDevice(id, dto));
    }

    /**
     * Delete a device
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDevice(@PathVariable Long id) {
        deviceService.deleteDevice(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Device heartbeat (device is alive)
     */
    @PostMapping("/{id}/heartbeat")
    public ResponseEntity<Void> updateHeartbeat(@PathVariable Long id) {
        deviceService.updateHeartbeat(id);
        return ResponseEntity.ok().build();
    }

    /**
     * Mark device manually offline
     */
    @PostMapping("/{id}/offline")
    public ResponseEntity<Void> markOffline(@PathVariable Long id) {
        deviceService.markOffline(id);
        return ResponseEntity.ok().build();
    }
}
