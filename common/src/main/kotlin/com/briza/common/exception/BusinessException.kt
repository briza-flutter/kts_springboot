package com.briza.common.exception

/**
 * 业务异常
 *
 * 在 domain / application 层中，业务规则不满足时抛出此异常。
 * web 层的 GlobalExceptionHandler 会捕获并转换为统一响应格式。
 *
 * @param errorCode 错误码枚举，包含 code、httpStatus 和默认 msg
 * @param detail    补充信息，会追加到 msg 一起返回给前端（可选）
 */
class BusinessException(
    val errorCode: ErrorCode,
    val detail: String? = null
) : RuntimeException(detail ?: errorCode.msg)
