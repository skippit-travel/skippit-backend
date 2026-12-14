package com.skippit.nausys;

import com.skippit.common.Trip;
import com.skippit.provider.CatalogueProvider;
import com.skippit.provider.ImportRequest;
import com.skippit.provider.ImportRun;
import com.skippit.provider.ImportScopeKind;
import com.skippit.provider.ImportTrigger;
import com.skippit.provider.ProviderConnection;
import com.skippit.provider.ProviderType;
import com.skippit.provider.SuppliedYacht;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@Component
public class NausysCatalogue implements CatalogueProvider {
    static final String ACCOUNT = "default";

    private final NausysDownload download;
    private final NausysApply apply;
    private final NausysOccupancy occupancy;

    public NausysCatalogue(NausysDownload download, NausysApply apply, NausysOccupancy occupancy) {
        this.download = download;
        this.apply = apply;
        this.occupancy = occupancy;
    }

    @Override
    public ProviderType type() {
        return ProviderType.NAUSYS;
    }

    @Override
    public void download(ProviderConnection connection, ImportTrigger trigger) {
        requireAccount(connection);
        download.downloadAll(connection, trigger);
    }

    @Override
    public void downloadScope(ProviderConnection connection, ImportScopeKind kind, String scope) {
        requireAccount(connection);
        if (kind == ImportScopeKind.OCCUPANCY) {
            occupancy.refreshScope(connection, scope);
            return;
        }
        download.downloadScope(connection, kind, scope);
    }

    @Override
    public List<ImportRun> apply(ProviderConnection connection, ImportRequest request) {
        return apply.apply(connection.getId(), request);
    }

    @Override
    public Map<String, List<SuppliedYacht>> supply(ProviderConnection connection) {
        requireAccount(connection);
        return apply.supply(connection.getId());
    }

    @Override
    public boolean ownerAccess() {
        return true;
    }

    @Override
    public void refreshOccupancy(ProviderConnection connection) {
        requireAccount(connection);
        occupancy.refresh(connection);
    }

    @Override
    public Occupancy occupancy(ProviderConnection connection, Trip trip, Long vesselId) {
        return occupancy.coverage(connection.getId(), trip, vesselId);
    }

    static void requireAccount(ProviderConnection connection) {
        if (!ACCOUNT.equals(connection.getAccount())) {
            throw new ResponseStatusException(HttpStatus.FAILED_DEPENDENCY, "Only the configured Nausys account can be read");
        }
    }
}
