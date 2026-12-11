package com.nexaracertificaterenewaldashboard.api.support;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Type;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpInputMessage;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.servlet.mvc.method.annotation.RequestBodyAdviceAdapter;

/** Keeps a request record's body as sent, so every wrong type in it is reported (RequestValidation.wholeBody). */
@ControllerAdvice
public class RequestBodyCapture extends RequestBodyAdviceAdapter {
  @Override
  public boolean supports(MethodParameter parameter, Type targetType, Class<? extends HttpMessageConverter<?>> converterType) {
    return isRequestRecord(parameter.getParameterType());
  }

  /** A generated request record (it lists its fields' JSON kinds). */
  static boolean isRequestRecord(Class<?> type) {
    try {
      type.getField("KINDS");
      return true;
    } catch (NoSuchFieldException e) {
      return false;
    }
  }

  @Override
  public HttpInputMessage beforeBodyRead(HttpInputMessage message, MethodParameter parameter, Type targetType, Class<? extends HttpMessageConverter<?>> converterType) throws IOException {
    byte[] body = message.getBody().readAllBytes();
    RequestAttributes attributes = RequestContextHolder.getRequestAttributes();
    if (attributes != null) attributes.setAttribute(RequestValidation.RAW_BODY, body, RequestAttributes.SCOPE_REQUEST);
    return new HttpInputMessage() {
      @Override
      public InputStream getBody() {
        return new ByteArrayInputStream(body);
      }

      @Override
      public HttpHeaders getHeaders() {
        return message.getHeaders();
      }
    };
  }
}
