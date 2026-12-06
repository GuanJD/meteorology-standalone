package cn.iocoder.meteorology.common.exception;

/**
 * 气象模块统一异常。
 */
public class MeteorologyException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final String code;

    public MeteorologyException(String message) {
        this(null, message);
    }

    public MeteorologyException(String code, String message) {
        super(message);
        this.code = code;
    }

    public MeteorologyException(String code, String message, Throwable cause) {
        super(message, cause);
        this.code = code;
    }

    public String getCode() {
        return code;
    }

}
