package com.tnt.skipper.dto.account.business;

import java.io.Serializable;
import java.util.List;

/**
 *
 * @author TnT
 *
 */
public class SkipperAccountDto implements Serializable {
    private static final long serialVersionUID = 1L;

    private String bio;
    private String phone;
    private List<Long> languages;

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public List<Long> getLanguages() {
        return languages;
    }

    public void setLanguages(List<Long> languages) {
        this.languages = languages;
    }
}
