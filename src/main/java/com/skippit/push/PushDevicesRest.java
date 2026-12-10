package com.skippit.push;

import com.skippit.security.model.AuthUser;
import com.skippit.security.utils.CurrentUser;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/push-devices")
public class PushDevicesRest {
    private final PushDeviceService pushDeviceService;

    public PushDevicesRest(PushDeviceService pushDeviceService) {
        this.pushDeviceService = pushDeviceService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void register(@CurrentUser AuthUser authUser, @Valid @RequestBody PushDeviceDto dto) {
        pushDeviceService.register(authUser.getId(), dto.token());
    }

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remove(@CurrentUser AuthUser authUser, @Valid @RequestBody PushDeviceDto dto) {
        pushDeviceService.remove(authUser.getId(), dto.token());
    }
}
