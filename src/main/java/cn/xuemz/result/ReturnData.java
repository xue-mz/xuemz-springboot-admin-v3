package cn.xuemz.result;

import cn.xuemz.constants.Constants;
import cn.xuemz.enums.CustomExceptionEnums;
import cn.xuemz.exception.BusinessException;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 响应对象封装
 *
 * @author xue_mz
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReturnData<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    private static final String SUCCESS_MSG = "成功";

    /**
     * 状态码
     */
    private String code;
    /**
     * 信息
     */
    private String msg;
    /**
     * 返回数据
     */
    private T data;

    public static <T> ReturnData<T> ok(T data) {
        ReturnData<T> result = new ReturnData<>();
        result.code = Constants.RESPONSE_SUCCESS_STATUS_CODE;
        result.msg = SUCCESS_MSG;
        result.data = data;
        return result;
    }

    public static ReturnData<Void> ok() {
        return ok(null);
    }

    public static <T> ReturnData<T> fail(BusinessException businessException) {
        ReturnData<T> result = new ReturnData<>();
        result.code = businessException.getCode();
        result.msg = businessException.getMsg();
        return result;
    }

    public static <T> ReturnData<T> fail(CustomExceptionEnums exceptionEnum) {
        return fail(new BusinessException(exceptionEnum));
    }

}
