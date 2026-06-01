package com.example.lotterysystem.dao.dataobject;

import lombok.Data;

import java.io.Serializable;


@Data
public class BaseDO implements Serializable {
    private  long id;
    private Data gmtCreate;
    private Data gmtModified;
}
