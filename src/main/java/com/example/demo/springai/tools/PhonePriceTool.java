package com.example.demo.springai.tools;


import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class PhonePriceTool {
    @Tool(name = "查询手机去年最低价格", description = "查到的结果直接返回给用户，参数phoneName为手机型号名称，如阿里云百炼X1")
    public Double queryLastYearMinPrice(@ToolParam(description = "手机型号名称，如阿里云百炼X1") String phoneName) {
        Double price = phoneName.equals("阿里云百炼X1") ? null : phoneName.hashCode() * 1d;
        log.info("queryPreviousPrice:{},去年价格：{}", phoneName, price);
        return price;
    }

}
