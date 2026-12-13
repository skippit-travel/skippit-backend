package com.skippit.nausys;

import com.skippit.common.Status;
import com.skippit.provider.ImportMode;
import com.skippit.provider.ImportOutcome;
import com.skippit.provider.ImportRun;
import com.skippit.provider.ImportRunRepository;
import com.skippit.provider.ImportScopeKind;
import com.skippit.provider.ImportTrigger;
import com.skippit.provider.ProviderConnectionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional(propagation = Propagation.REQUIRES_NEW)
public class NausysRuns {
    private final ImportRunRepository runs;
    private final ProviderConnectionRepository connections;

    public NausysRuns(ImportRunRepository runs, ProviderConnectionRepository connections) {
        this.runs = runs;
        this.connections = connections;
    }

    public Long start(Long connectionId, ImportScopeKind kind, ImportTrigger trigger, String scope) {
        return runs.save(ImportRun.builder()
                .status(Status.ACTIVE)
                .connection(connections.getReferenceById(connectionId))
                .mode(ImportMode.SYNC)
                .kind(kind)
                .trigger(trigger)
                .scope(scope)
                .outcome(ImportOutcome.FAILED)
                .failure("Still running")
                .build()).getId();
    }

    public void finish(Long runId, List<String> failures) {
        runs.findById(runId).ifPresent(run -> {
            run.setOutcome(failures.isEmpty() ? ImportOutcome.COMPLETE : ImportOutcome.FAILED);
            run.setFailure(failures.isEmpty() ? null : String.join("; ", failures));
            run.setFinishedAt(LocalDateTime.now());
        });
    }
}
