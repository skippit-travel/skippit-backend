package com.tnt.skipper.model.role;

import com.tnt.skipper.model.base.BaseModel;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.Parameter;

import javax.persistence.*;

/**
 *
 * @author Thanos Tourikas
 *
 */
@Entity
@Table(name = "skpr_permission", indexes = {
        @Index(columnList = "id", name = "skpr_permission_id_idx")
})
@GenericGenerator(
        name = "SEQ_STORE",
        strategy = "org.hibernate.id.enhanced.SequenceStyleGenerator",
        parameters = {
                @Parameter(name = "sequence_name", value = "skpr_permission_id_seq"),
                @Parameter(name = "initial_value", value = "1"),
                @Parameter(name = "increment_size", value = "1")
        }
)
public class Permission extends BaseModel {
}
