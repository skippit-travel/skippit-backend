package com.tnt.skipper.model.user;

import com.tnt.skipper.model.BaseModel;

import javax.persistence.*;
import java.time.LocalDate;

/**
 *
 * @author TnT
 *
 */
@Entity
@Table(name = "skpr_user_details", indexes = {
        @Index(columnList = "id", name = "skpr_user_details_id_idx")
})
@SequenceGenerator(name = "SEQ_STORE", sequenceName = "skpr_user_details_id_seq", allocationSize = 1)
public class UserDetails extends BaseModel {

    @Column(name = "first_name")
    private String firstName;

    @Column(name = "last_name")
    private String lastName;

    @Column(name = "birthdate")
    private LocalDate birthdate;

//    @Enumerated(EnumType.STRING)
//    @Column(name = "gender", insertable = true, updatable = true)
//    private Gender gender;

//    @Embedded
//    private Location location = new Location();

    /**
     * Default Constructor
     */
    public UserDetails() {}

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public LocalDate getBirthdate() {
        return birthdate;
    }

    public void setBirthdate(LocalDate birthdate) {
        this.birthdate = birthdate;
    }

//    public Gender getGender() {
//        return gender;
//    }
//
//    public void setGender(Gender gender) {
//        this.gender = gender;
//    }
//
//    public Location getLocation() {
//        return location;
//    }
//
//    public void setLocation(Location location) {
//        this.location = location;
//    }
}
