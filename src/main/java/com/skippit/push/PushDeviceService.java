package com.skippit.push;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;

@Service
@Transactional
public class PushDeviceService {
    private final PushDeviceRepository repo;

    public PushDeviceService(PushDeviceRepository repo) {
        this.repo = repo;
    }

    public void register(Long userId, String token) {
        repo.register(token, userId);
    }

    public void remove(Long userId, String token) {
        repo.deleteByTokenAndUserId(token, userId);
    }

    public void removeAll(Collection<String> tokens) {
        repo.deleteByTokenIn(tokens);
    }

    @Transactional(readOnly = true)
    public List<String> tokensOf(Collection<Long> userIds) {
        return repo.findAllByUserIdIn(userIds).stream().map(PushDevice::getToken).toList();
    }
}
