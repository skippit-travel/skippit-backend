package com.skippit.nausys.model;

import lombok.*;

import java.io.Serializable;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NssYachtImage implements Serializable {
    private String src;
    private Boolean catalogPhoto;
    private Boolean layoutPicture;
    private Boolean mainPicture;
}
