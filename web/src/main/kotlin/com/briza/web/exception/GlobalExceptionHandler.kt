package com.briza.web.exception

import com.briza.web.response.AjaxResult
import com.briza.common.exception.BusinessException
import com.briza.common.log.logger
import jakarta.validation.ConstraintViolationException
import org.springframework.http.HttpStatus
import org.springframework.security.access.AccessDeniedException
import org.springframework.security.authorization.AuthorizationDeniedException
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.MissingServletRequestParameterException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.method.annotation.HandlerMethodValidationException
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException
import org.springframework.http.converter.HttpMessageNotReadableException
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import org.springframework.http.ResponseEntity
import tools.jackson.databind.exc.InvalidFormatException


@RestControllerAdvice
class GlobalExceptionHandler {

    @ExceptionHandler(BusinessException::class)
    fun handleBusinessException(ex: BusinessException): ResponseEntity<AjaxResult<*>> {
        return ResponseEntity
            .status(ex.errorCode.httpStatus)
            .body(AjaxResult.fromBusinessException(ex))
    }

    //类型转换错误
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ApiResponses(
        ApiResponse(
            responseCode = "400",
            description = "Bad Request - 参数错误"
        )
    )
    @ExceptionHandler(MethodArgumentTypeMismatchException::class)
    fun handleTypeMismatchException(ex: MethodArgumentTypeMismatchException): AjaxResult<*> {
        val paramName = ex.name
        val requiredType = ex.requiredType?.simpleName ?: "unknown"
        val message = "Failed to convert parameter '$paramName' to type '$requiredType'. Invalid value: '${ex.value}'"
        return AjaxResult.error(HttpStatus.BAD_REQUEST.value(), message)
    }

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(HandlerMethodValidationException::class)
    fun handleHandlerMethodValidationException(ex: HandlerMethodValidationException): AjaxResult<*> {
        val errors = mutableMapOf<String, String>()
        ex.allErrors.forEach { error ->
            errors["validation_error"] = error.defaultMessage ?: "Invalid parameter"
        }
        return AjaxResult.error(
            HttpStatus.BAD_REQUEST.value(),
            errors.entries.joinToString("; ") { "${it.key}: ${it.value}" })
    }

    /// 注解校验 入参错误。业务异常
    @ExceptionHandler(ConstraintViolationException::class)
    fun handleConstraintViolationException(ex: ConstraintViolationException): AjaxResult<*> {
        val errors = mutableMapOf<String, String>()
        ex.constraintViolations.forEach { violation ->
            // 从属性路径 (例如 "greeting.age" 或 "greeting.arg1") 提取最后的参数名
            val fieldPath = violation.propertyPath.toString()
            val fieldName = if (fieldPath.contains(".")) fieldPath.substringAfterLast(".") else fieldPath
            errors[fieldName] = violation.message
        }
        return AjaxResult.error(
            HttpStatus.BAD_REQUEST.value(),
            msg = errors.entries.joinToString("; ") { "${it.key}: ${it.value}" })
    }

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(MissingServletRequestParameterException::class)
    fun handleMissingServletRequestParameterException(ex: MissingServletRequestParameterException): AjaxResult<*> {
        val msg = "Parameter '${ex.parameterName}' is missing"
        return AjaxResult.error(HttpStatus.BAD_REQUEST.value(), msg)
    }

    /// 注解校验 入参错误。业务异常
    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun handleMethodArgumentNotValidException(ex: MethodArgumentNotValidException): AjaxResult<*> {
        val errors = mutableMapOf<String, String>()
        ex.bindingResult.fieldErrors.forEach { error ->
            errors[error.field] = error.defaultMessage ?: "Invalid value"
        }
        return AjaxResult.error(
            HttpStatus.BAD_REQUEST.value(),
            msg = errors.entries.joinToString("; ") { "${it.key}: ${it.value}" })
    }

    // body 没解析成功 或者 类型转换不成功
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(HttpMessageNotReadableException::class)
    fun handleHttpMessageNotReadableException(ex: HttpMessageNotReadableException): AjaxResult<*> {
        val message = if (ex.message?.contains("Required request body is missing") == true) {
            // 如果是没有传 body
            "Required request body is missing"
        } else {
            val string = when (ex.cause) {
                is InvalidFormatException -> {
                    "value:" + (ex.cause as InvalidFormatException).value.toString() + "type error"
                }

                else -> "request params error"
            }
            string
        }
        return AjaxResult.error(HttpStatus.BAD_REQUEST.value(), message)
    }

    @ResponseStatus(HttpStatus.FORBIDDEN)
    @ApiResponses(
        ApiResponse(
            responseCode = "403",
            description = "Forbidden - 没有权限"
        )
    )
    @ExceptionHandler(AccessDeniedException::class, AuthorizationDeniedException::class)
    fun handleAccessDeniedException(ex: Exception): AjaxResult<*> {
        return AjaxResult.error(HttpStatus.FORBIDDEN.value(), ex.message ?: "Access Denied")
    }


    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    @ApiResponses(
        ApiResponse(
            responseCode = "500",
            description = "Internal Server Error - General",
        )
    )
    @ExceptionHandler(Exception::class)
    fun handleGeneralException(ex: Exception): AjaxResult<*> {
        logger().error(ex.message ?: "An unexpected error occurred")
        return AjaxResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), ex.message ?: "An unexpected error occurred")
    }
}
