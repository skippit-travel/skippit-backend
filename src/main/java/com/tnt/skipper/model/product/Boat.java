package com.tnt.skipper.model.product;

import com.tnt.skipper.model.base.BaseModel;
import lombok.*;
import org.hibernate.Hibernate;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.Parameter;

import javax.persistence.Entity;
import javax.persistence.Index;
import javax.persistence.Table;
import java.util.Objects;

/**
 * @author TnT
 */
@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
//@RequiredArgsConstructor
@Entity
@Table(name = "skp_boat", indexes = {
        @Index(columnList = "id", name = "boat_id_idx")
})
@GenericGenerator(
        name = "SEQ_STORE",
        strategy = "org.hibernate.id.enhanced.SequenceStyleGenerator",
        parameters = {
                @Parameter(name = "sequence_name", value = "boat_id_seq"),
                @Parameter(name = "initial_value", value = "1"),
                @Parameter(name = "increment_size", value = "1")
        }
)
public class Boat extends BaseModel {

    private Integer year;
    private Integer capacity;
    private Integer cabins;
    private Integer berths;
    private Integer toilets;
    private Integer length;
    private Integer beam;
    private Integer draft;


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || Hibernate.getClass(this) != Hibernate.getClass(o)) return false;
        Boat boat = (Boat) o;
        return id != null && Objects.equals(id, boat.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
