package cn.iocoder.meteorology.common.exception;

/**
 * 气象模型数据尚未发布（HTTP 404）。
 */
public class ModelDataNotReadyException extends MeteorologyException {

    private static final long serialVersionUID = 1L;

    public static final String CODE = "CONNECT_MODEL_DATA_NOT_EXISTS";

    public ModelDataNotReadyException(String message) {
        super(CODE, message);
    }

}
