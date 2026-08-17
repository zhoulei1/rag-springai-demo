package com.example.demo.springai.pojo;

import com.example.demo.springai.enums.AiTypeEnum;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class QueryVo {
    private AiTypeEnum aiType;
    private String message;
    private String chatId;
    private String userId;

}
