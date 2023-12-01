package com.tnt.skipper.model.product.yacht;

import lombok.*;

import java.io.Serializable;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class YachtImage implements Serializable {
    private String src;
    private Boolean catalogPhoto;
    private Boolean layoutPicture;
    private Boolean mainPicture;
}
