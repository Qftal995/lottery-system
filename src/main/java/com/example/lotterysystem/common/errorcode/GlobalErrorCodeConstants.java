package com.example.lotterysystem.common.errorcode;

public class GlobalErrorCodeConstants {
    public static final ErrorCode SUCCESS = new ErrorCode(200, "成功");


    public static final ErrorCode INTERNAL_SERVER_ERROR = new ErrorCode(500, "系统异常");


    public static final ErrorCode UNKNOWN = new ErrorCode(999, "未知错误");
}
