package com.wn.utils;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

//封装分页之后的信息
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PageResult {

    private Integer pageNum;//当前页
    private Integer pageSize;//每页显示条数
    private Long total;//总条数
    private Object result;//每页实际显示数据

}
