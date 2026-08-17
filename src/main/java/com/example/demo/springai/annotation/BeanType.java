package com.example.demo.springai.annotation;

import com.example.demo.springai.enums.AiTypeEnum;
import org.springframework.stereotype.Service;

import java.lang.annotation.*;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Service
public @interface BeanType {

    AiTypeEnum value() default AiTypeEnum.QIANWEN;
}
