package com.example.lotterysystem.controller.result;

import lombok.Data;

import java.io.Serializable;
@Data
public class BaseUserLoginResult implements Serializable {


    private Long userId;
    private String userName;
    private String identity;



}
