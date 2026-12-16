package com.wn.utils;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ResponseEntity {

    private Integer code;
    private String msg;
    private Object data;

    public static ResponseEntity ok(){
        return new ResponseEntity(200,"请求成功",null);
    }

    public static ResponseEntity ok(Object data){
        return new ResponseEntity(200,"请求成功",data);
    }


    public static ResponseEntity error(){
        return new ResponseEntity(500,"请求失败",null);
    }

    public ResponseEntity code(Integer code){
        this.code = code;
        return this;
    }

    public ResponseEntity msg(String msg){
        this.msg = msg;
        return this;
    }


    public ResponseEntity data(Object data){
        this.data = data;
        return this;
    }
}
