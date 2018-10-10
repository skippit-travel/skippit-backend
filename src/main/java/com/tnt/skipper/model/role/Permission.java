package com.tnt.skipper.model.role;

import com.tnt.skipper.model.BaseModel;

import javax.persistence.*;

/**
 *
 * @author Thanos Tourikas
 *
 */
@Entity
@Table(name = "skpr_permission",
        indexes = {
                @Index(columnList = "id", name = "skpr_permission_id_idx")
        })
@SequenceGenerator(name = "SEQ_STORE", sequenceName = "skpr_permission_id_seq", allocationSize = 1)
public class Permission extends BaseModel {
}
