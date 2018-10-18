package com.tnt.skipper.model.language;

import com.tnt.skipper.model.BaseModel;
import com.tnt.skipper.model.account.business.BusinessAccount;

import javax.persistence.*;

/**
 *
 * @author TnT
 *
 */
@Entity
@Table(name = "skpr_business_account_language_assoc",
        indexes = {
                @Index(columnList = "id", name = "skpr_business_account_language_assoc_id_idx"),
                @Index(columnList = "account_fk", name = "skpr_business_account_language_assoc_account_fk_idx"),
                @Index(columnList = "language_fk", name = "skpr_business_account_language_assoc_language_fk_idx")
        })
@SequenceGenerator(name = "SEQ_STORE", sequenceName = "skpr_business_account_language_assoc_seq", allocationSize = 1)
public class BusinessAccountLanguageAssoc extends BaseModel {

    @ManyToOne
    @JoinColumn(name = "account_fk")
    private BusinessAccount account;

    @ManyToOne
    @JoinColumn(name = "language_fk")
    private Language language;

    /**
     * Constructor
     *
     */
    public BusinessAccountLanguageAssoc() {}

    /**
     * Constructor
     *
     * @param account
     * @param language
     */
    public BusinessAccountLanguageAssoc(BusinessAccount account, Language language) {
        this.account = account;
        this.language = language;
    }

    public BusinessAccount getAccount() {
        return account;
    }

    public void setAccount(BusinessAccount account) {
        this.account = account;
    }

    public Language getLanguage() {
        return language;
    }

    public void setLanguage(Language language) {
        this.language = language;
    }
}
