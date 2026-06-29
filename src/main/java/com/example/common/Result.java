package com.example.common;

/**
 * 全局统一返回结果类（泛型版+静态工具方法）
 */
public class Result<T> {
    private int code;
    private String msg;
    private T data;
    private Boolean success;

    // 兼容原有构造（不影响旧代码）
    public Result(int code, String msg, Object data) {
        this.code = code;
        this.msg = msg;
        this.data = (T) data;
        this.success = code == 200;
    }

    // 泛型构造
    public Result(int code, String msg, T data, Boolean success) {
        this.code = code;
        this.msg = msg;
        this.data = data;
        this.success = success;
    }

    // 静态成功方法（无数据）
    public static <T> Result<T> success(String msg) {
        return new Result<>(200, msg, null, true);
    }

    // 在Result类中新增静态方法
    public static <T> Result<T> unauthorized(String msg) {
        return new Result<>(401, msg, null, false);
    }
    // 静态成功方法（有数据）
    public static <T> Result<T> success(String msg, T data) {
        return new Result<>(200, msg, data, true);
    }

    // 静态失败方法（无数据）
    public static <T> Result<T> error(String msg) {
        return new Result<>(500, msg, null, false);
    }

    // 静态失败方法（自定义状态码）
    public static <T> Result<T> error(int code, String msg) {
        return new Result<>(code, msg, null, false);
    }

    // 客户端参数错误（code=400）
    public static <T> Result<T> badRequest(String msg) {return new Result<>(400, msg, null, false);}
    // get/set方法
    public int getCode() { return code; }
    public void setCode(int code) { this.code = code; }

    public String getMsg() { return msg; }
    public void setMsg(String msg) { this.msg = msg; }

    public T getData() { return data; }
    public void setData(T data) { this.data = data; }

    public Boolean getSuccess() { return success; }
    public void setSuccess(Boolean success) { this.success = success; }
}