package com.skippit.provider;

import com.skippit.user.User;
import com.skippit.yacht.ListingManager;

import java.util.List;

public record ImportRequest(ImportMode mode, ImportTrigger trigger, ListingManager manager, User owner, List<SuppliedYacht> yachts) {
}
