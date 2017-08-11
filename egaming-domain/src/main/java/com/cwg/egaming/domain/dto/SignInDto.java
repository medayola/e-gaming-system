package com.cwg.egaming.domain.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;

/**
 * Created by Abiodun.Ayeola on 7/10/2017.
 */
@Data
@Builder
@AllArgsConstructor
public class SignInDto implements Serializable {

    private String email;
    private String password;
    private String loginError;
}
