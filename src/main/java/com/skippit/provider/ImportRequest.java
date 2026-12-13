package com.skippit.provider;

import com.skippit.user.User;
import com.skippit.yacht.ListingManager;

import java.util.List;

public record ImportRequest(ImportMode mode, ImportTrigger trigger, ListingManager manager, User owner, List<SuppliedYacht> yachts, boolean presentation, boolean calendar) {
    public ImportRequest(ImportMode mode, ImportTrigger trigger, ListingManager manager, User owner, List<SuppliedYacht> yachts) {
        this(mode, trigger, manager, owner, yachts, true, true);
    }

    public static ImportRequest byOwner(ImportMode mode, User owner, boolean presentation, boolean calendar) {
        return new ImportRequest(mode, ImportTrigger.OWNER, ListingManager.OWNER, owner, null, presentation, calendar);
    }

    public boolean byOwner() {
        return trigger == ImportTrigger.OWNER;
    }
}
