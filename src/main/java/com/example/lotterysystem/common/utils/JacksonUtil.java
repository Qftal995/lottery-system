package com.example.lotterysystem.common.utils;

import com.fasterxml.jackson.core.JacksonException;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.json.JsonParseException;
import java.util.List;
import java.util.concurrent.Callable;

public class JacksonUtil {
    //使用单例模式
    private  final static ObjectMapper OBJECT_MAPPER;
    static {
        OBJECT_MAPPER = new ObjectMapper();
    }

    public static ObjectMapper getObjectMapper() {
        return OBJECT_MAPPER;
    }

    private  static  <T> T tryParse(Callable<T> parser) {
       return tryParse(parser, JacksonException.class);
    }

    private  static  <T> T tryParse(Callable<T> parser, Class<? extends Exception> check) {
        try {
            return parser.call();
        } catch (Exception var4) {
            Exception ex = var4;
            if (check.isAssignableFrom(ex.getClass())) {
                throw new JsonParseException(ex);
            }

            throw new IllegalStateException(ex);
        }
    }


    /**
     * 对象序列化为 JSON 字符串
     * 将任意 Java 对象转换为标准的 JSON 格式字符串
     *
     * @param object 待序列化的 Java 对象（支持任意类型）
     * @return 序列化后的 JSON 字符串
     * @throws JsonParseException 序列化失败时抛出（如对象循环引用、不支持的类型等）
     */
    //序列化方法
    public static String writeValueAsString(Object object) {
        return JacksonUtil.tryParse(() -> {
            return JacksonUtil.getObjectMapper().writeValueAsString(object);
        });
    }

    /**
     * JSON 字符串反序列化为指定类型的 Java 对象
     * 适用于解析单个对象（非集合类型）
     * @param content   待解析的 JSON 字符串
     * @param valueType 目标 Java 类型的 Class 对象
     * @param <T>       目标对象的泛型类型
     * @return 反序列化后的 Java 对象
     * @throws JsonParseException 反序列化失败时抛出（如 JSON 格式错误、类型不匹配等）
     */
    //反序列化方法
    public static <T> T readValue(String content, Class<T> valueType) {
        return JacksonUtil.tryParse(() -> {
            return JacksonUtil.getObjectMapper().readValue(content, valueType);
        });
    }

    /**
     * JSON 字符串反序列化为指定类型的 List 集合
     * 解决泛型擦除问题，通过 JavaType 明确集合的泛型参数
     *
     * @param content      待解析的 JSON 字符串（数组格式）
     * @param paramClasses List 中元素的类型 Class 对象
     * @param <T>          List 集合的泛型类型
     * @return 反序列化后的 List 集合
     * @throws JsonParseException 反序列化失败时抛出（如 JSON 非数组格式、元素类型不匹配等）
     */
    public static <T> T readListValue(String content, Class<?> paramClasses) {
        JavaType javaType = JacksonUtil.getObjectMapper().getTypeFactory()
                .constructParametricType(List.class, paramClasses);
        return JacksonUtil.tryParse(() -> {
            return JacksonUtil.getObjectMapper().readValue(content, javaType);
        });
    }

}
