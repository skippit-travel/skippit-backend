package com.skippit.storage;

public enum UploadType {
    CV,
    USER,
    GALLERY,
    COMPANY_LOGO,
    QUALIFICATION,
    IDENTITY_CARD,
    OWNERSHIP_PROOF;

    public boolean isStoredPrivately() {
        return this == OWNERSHIP_PROOF;
    }
}
