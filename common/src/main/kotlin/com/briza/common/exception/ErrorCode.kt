package com.briza.common.exception

/**
 * 业务错误码枚举
 *
 * 编码规则: {模块前缀}{序号}
 * - 1xxxx  认证/授权 (AUTH)
 * - 2xxxx  用户管理 (USER)
 * - 3xxxx  通用业务 (BIZ)
 * - 9xxxx  系统级   (SYS)
 *
 * @param code       业务错误码（前端根据此值做国际化）
 * @param httpStatus 建议的 HTTP 状态码
 * @param msg        默认可读提示信息（兜底文案）
 */
interface ErrorCode {
    val code: Int
    val httpStatus: Int
    val msg: String
}


enum class CommonErrorCode(
    override val code: Int,
    override val httpStatus: Int,
    override val msg: String
) : ErrorCode {
    // ─── 认证模块 1xxxx ───
    AUTH_INVALID_CREDENTIALS(10001, 401, "用户名或密码错误"),
    AUTH_TOKEN_EXPIRED(10002, 401, "登录已过期，请重新登录"),
    AUTH_TOKEN_INVALID(10003, 401, "无效的认证令牌"),
    AUTH_ACCESS_DENIED(10004, 403, "没有操作权限"),
    AUTH_ACCOUNT_LOCKED(10005, 403, "账号已被锁定"),

    // ─── 用户模块 2xxxx ───
    USER_NOT_FOUND(20001, 404, "用户不存在"),
    USER_ALREADY_EXISTS(20002, 409, "用户已存在"),
    USER_DISABLED(20003, 403, "用户已被禁用"),

    // ─── 通用业务 3xxxx ───
    BIZ_ILLEGAL_OPERATION(30001, 400, "非法操作"),
    BIZ_DATA_NOT_FOUND(30002, 404, "数据不存在"),
    BIZ_DUPLICATE_DATA(30003, 409, "数据已存在"),
    BIZ_PARAM_ERROR(30004, 400, "参数错误"),

    // ─── 系统模块 9xxxx ───
    SYS_INTERNAL_ERROR(90001, 500, "系统内部错误"),
    SYS_SERVICE_UNAVAILABLE(90002, 503, "服务暂不可用"),
    SYS_RATE_LIMIT(90003, 429, "请求过于频繁，请稍后再试"),
}
