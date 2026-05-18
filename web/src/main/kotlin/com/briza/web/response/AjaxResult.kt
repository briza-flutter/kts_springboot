package com.briza.web.response

import com.briza.common.exception.BusinessException


data class AjaxResult<T>(
    val code: Int,
    val msg: String,
    val data: T? = null
) {
    companion object {
        private const val SUCCESS_CODE = 200
        private const val ERROR_CODE = 500

        fun <T> success(data: T? = null, msg: String = "Success"): AjaxResult<T> {
            return AjaxResult(SUCCESS_CODE, msg, data)
        }

        fun error(code: Int = ERROR_CODE, msg: String = "Error"): AjaxResult<Nothing> {
            return AjaxResult(code, msg, null)
        }

        fun fromBusinessException(ex: BusinessException): AjaxResult<Nothing> {
            val finalMsg = if (ex.detail != null) {
                "${ex.errorCode.msg}: ${ex.detail}"
            } else {
                ex.errorCode.msg
            }
            return AjaxResult(ex.errorCode.code, finalMsg, null)
        }
    }
}

 fun <T> T.toAjaxResult(): AjaxResult<T> {
    return AjaxResult.success(this)
}
