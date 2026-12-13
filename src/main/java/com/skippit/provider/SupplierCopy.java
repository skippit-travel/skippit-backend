package com.skippit.provider;

import com.skippit.common.Status;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Transactional(propagation = Propagation.REQUIRES_NEW)
public class SupplierCopy {
    private static final int LOSS_CHECK_MINIMUM = 4;

    private final SupplierRecordRepository records;
    private final ImportScopeRepository scopes;
    private final ProviderConnectionRepository connections;
    private final ImportRunRepository runs;

    public SupplierCopy(SupplierRecordRepository records, ImportScopeRepository scopes, ProviderConnectionRepository connections, ImportRunRepository runs) {
        this.records = records;
        this.scopes = scopes;
        this.connections = connections;
        this.runs = runs;
    }

    public void attempt(Long connectionId, ImportScopeKind kind, String scope) {
        scope(connectionId, kind, scope).setLastAttemptAt(LocalDateTime.now());
    }

    public void fail(Long connectionId, ImportScopeKind kind, String scope, String reason) {
        scope(connectionId, kind, scope).failed(reason, LocalDateTime.now());
    }

    public void succeed(Long connectionId, ImportScopeKind kind, String scope, int count) {
        scope(connectionId, kind, scope).succeeded(count, LocalDateTime.now());
    }

    public boolean publish(Long connectionId, Long runId, ImportScopeKind kind, String scope, String recordKind, Map<String, String> payloads, LocalDateTime retrievedAt) {
        ImportScope state = scope(connectionId, kind, scope);
        Map<String, SupplierRecord> stored = records.findAllByConnectionIdAndKindAndScope(connectionId, recordKind, scope).stream()
                .collect(Collectors.toMap(SupplierRecord::getExternalKey, Function.identity()));
        long current = stored.values().stream().filter(SupplierRecord::isCurrent).count();
        long lost = stored.values().stream().filter(record -> record.isCurrent() && !payloads.containsKey(record.getExternalKey())).count();
        boolean suspicious = current > 0 && payloads.isEmpty() || current >= LOSS_CHECK_MINIMUM && lost * 2 > current;
        if (suspicious && !state.isAcceptLoss()) {
            state.failed("%d of %d records disappeared; the last good copy stays until an admin accepts the loss".formatted(lost, current), LocalDateTime.now());
            return false;
        }
        ProviderConnection connection = connections.getReferenceById(connectionId);
        ImportRun run = runId == null ? null : runs.getReferenceById(runId);
        payloads.forEach((key, payload) -> {
            SupplierRecord record = Optional.ofNullable(stored.get(key)).orElseGet(() -> SupplierRecord.builder()
                    .connection(connection)
                    .kind(recordKind)
                    .scope(scope)
                    .externalKey(key)
                    .build());
            record.setPayload(payload);
            record.setRetrievedAt(retrievedAt);
            record.setRetiredAt(null);
            record.setRun(run);
            records.save(record);
        });
        stored.values().stream()
                .filter(record -> record.isCurrent() && !payloads.containsKey(record.getExternalKey()))
                .forEach(record -> record.setRetiredAt(retrievedAt));
        state.succeeded(payloads.size(), LocalDateTime.now());
        return true;
    }

    private ImportScope scope(Long connectionId, ImportScopeKind kind, String scope) {
        return scopes.findByConnectionIdAndKindAndScope(connectionId, kind, scope)
                .orElseGet(() -> scopes.save(ImportScope.builder()
                        .status(Status.ACTIVE)
                        .connection(connections.getReferenceById(connectionId))
                        .kind(kind)
                        .scope(scope)
                        .build()));
    }
}
