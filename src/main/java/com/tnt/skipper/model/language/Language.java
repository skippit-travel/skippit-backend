package com.tnt.skipper.model.language;

import com.tnt.skipper.model.BaseModel;

import javax.persistence.Entity;
import javax.persistence.Index;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;

/**
 *
 * @author TnT
 *
 */
@Entity
@Table(name = "skpr_language",
        indexes = {
                @Index(columnList = "id", name = "skpr_language_id_idx")
        })
@SequenceGenerator(name = "SEQ_STORE", sequenceName = "skpr_language_id_seq", allocationSize = 1)
public class Language extends BaseModel {

    private String iso;
}
