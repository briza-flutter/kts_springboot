package com.briza.domain.exception
import com.briza.common.exception.ErrorCode
enum class DomainErrorCode(
    override val code: Int,
    override val httpStatus: Int,
    override val msg: String
) : ErrorCode {
    // ─── 领域特定业务 4xxxx ───
    DOMAIN_SPECIFIC_ERROR(40001, 400, "领域特定错误"),
    CONCURRENT_REQUEST(40009, 409, "请求正在处理中")
}
