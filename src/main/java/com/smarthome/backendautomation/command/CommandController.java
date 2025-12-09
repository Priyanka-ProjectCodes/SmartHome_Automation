package com.smarthome.backendautomation.command;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/commands")
@RequiredArgsConstructor
public class CommandController {

    private final CommandService commandService;

    /**
     * SEND COMMAND TO DEVICE
     * Example: POST /api/commands
     */
    @PostMapping
    public ResponseEntity<CommandResponseDto> sendCommand(@RequestBody CommandRequestDto dto) {
        CommandResponseDto response = commandService.sendCommand(dto);
        return ResponseEntity.ok(response);  // returns 200
    }

    /**
     * GET COMMAND BY ID
     * Example: GET /api/commands/15
     */
    @GetMapping("/{id}")
    public ResponseEntity<CommandResponseDto> getCommand(@PathVariable Long id) {
        return commandService.getCommandById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * LIST ALL COMMANDS FOR A DEVICE
     * Example: GET /api/commands/device/5
     */
    @GetMapping("/device/{deviceId}")
    public List<CommandResponseDto> getCommandsForDevice(@PathVariable Long deviceId) {
        return commandService.getCommandsForDevice(deviceId);
    }
}
