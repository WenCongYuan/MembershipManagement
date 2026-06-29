package com.example.controller;

import com.example.entity.SysUser;
import com.example.service.SysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@CrossOrigin(
        origins = "http://127.0.0.1:5500",  // 前端Live Server地址，必须和浏览器地址一致
        allowCredentials = "true",
        allowedHeaders = "*",
        methods = {RequestMethod.GET, RequestMethod.POST, RequestMethod.OPTIONS}
)
public class LoginController {

    @Autowired
    private SysUserService sysUserService;

    @PostMapping("/login")
    public Result login(@RequestParam String loginStr, @RequestParam String password) {
        SysUser user = sysUserService.login(loginStr, password);
        if (user != null) {
            return new Result(200, "登录成功", user);
        } else {
            return new Result(400, "账号/手机号/密码错误", null);
        }
    }

    // 必须加无参构造，否则JSON序列化会报错
    static class Result {
        private int code;
        private String msg;
        private Object data;

        public Result() {}

        public Result(int code, String msg, Object data) {
            this.code = code;
            this.msg = msg;
            this.data = data;
        }

        // 完整的get/set方法
        public int getCode() { return code; }
        public void setCode(int code) { this.code = code; }
        public String getMsg() { return msg; }
        public void setMsg(String msg) { this.msg = msg; }
        public Object getData() { return data; }
        public void setData(Object data) { this.data = data; }
    }
}