package cn.xuemz.exception;


import cn.xuemz.enums.CustomExceptionEnums;

/**
 * 业务异常处理
 *
 * @author xue_mz
 */
public class BusinessException extends RuntimeException {

    private static final long serialVersionUID = 2940508928394316476L;
    private String code;
    private String msg;

    public BusinessException() {
        super(CustomExceptionEnums.API_ERROR_CODE_9999.getMsg());
        this.code = CustomExceptionEnums.API_ERROR_CODE_9999.getCode();
        this.msg = CustomExceptionEnums.API_ERROR_CODE_9999.getMsg();
    }

    public BusinessException(String code, String msg) {
        super(msg);
        this.code = code;
        this.msg = msg;
    }

    public BusinessException(Throwable throwable) {
        super(throwable);
        this.msg = throwable.getMessage();
    }

    public BusinessException(String msg, Throwable throwable) {
        super(msg, throwable);
    }

    public BusinessException(CustomExceptionEnums customExceptionEnums) {
        super(customExceptionEnums.getMsg());
        this.code = customExceptionEnums.getCode();
        this.msg = customExceptionEnums.getMsg();
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }
}
