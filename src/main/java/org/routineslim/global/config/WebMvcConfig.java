package org.routineslim.global.config;

import org.routineslim.domain.subscription.service.PaymentCatchUpInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import lombok.RequiredArgsConstructor;

/** Spring MVC 설정. 지금은 밀린 청구 기록 채우기 인터셉터만 등록한다 */
@Configuration
@RequiredArgsConstructor
public class WebMvcConfig implements WebMvcConfigurer {

    private final PaymentCatchUpInterceptor paymentCatchUpInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(paymentCatchUpInterceptor);
    }
}
