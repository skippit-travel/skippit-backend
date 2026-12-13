package com.skippit.provider;

import com.skippit.location.MarketsChanged;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.event.TransactionalEventListener;

@Service
public class ConnectionJobs {
    private static final Logger logger = LoggerFactory.getLogger(ConnectionJobs.class);

    private final ProviderConnectionService connections;

    public ConnectionJobs(ProviderConnectionService connections) {
        this.connections = connections;
    }

    public void syncCatalogues(ImportTrigger trigger) {
        for (Long id : connections.findSyncingIds()) {
            try {
                connections.sync(id, trigger);
                connections.refreshOccupancy(id);
            }
            catch (RuntimeException e) {
                logger.error("Catalogue sync of connection {} failed", id, e);
            }
        }
    }

    public void refreshOccupancy() {
        for (Long id : connections.findSyncingIds()) {
            try {
                connections.refreshOccupancy(id);
            }
            catch (RuntimeException e) {
                logger.error("Occupancy refresh of connection {} failed", id, e);
            }
        }
    }

    @TransactionalEventListener
    public void reprocessAfterReview(SupplierGeographyChanged event) {
        try {
            connections.reprocess(event.connectionId());
        }
        catch (RuntimeException e) {
            logger.error("Reprocessing connection {} after a place review failed", event.connectionId(), e);
        }
    }

    @TransactionalEventListener
    public void reprocessAfterMarketChange(MarketsChanged event) {
        for (Long id : connections.findSyncingIds()) {
            try {
                connections.reprocess(id);
            }
            catch (RuntimeException e) {
                logger.error("Reprocessing connection {} after a market change failed", id, e);
            }
        }
    }
}
