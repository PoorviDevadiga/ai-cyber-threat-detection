package com.threatdetect.threat_detection.security;

import com.threatdetect.threat_detection.model.EventType;
import com.threatdetect.threat_detection.model.SecurityEvent;
import com.threatdetect.threat_detection.service.RuleEngineService;
import com.threatdetect.threat_detection.service.SecurityEventService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.AbstractAuthenticationFailureEvent;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Component
public class AuthenticationEventListener {

    private final SecurityEventService securityEventService;
    private final RuleEngineService ruleEngineService;

    public AuthenticationEventListener(SecurityEventService securityEventService,
                                       RuleEngineService ruleEngineService) {
        this.securityEventService = securityEventService;
        this.ruleEngineService = ruleEngineService;
    }

    @EventListener
    public void onSuccess(AuthenticationSuccessEvent event) {
        String username = event.getAuthentication().getName();
        HttpServletRequest request = getCurrentRequest();

        securityEventService.recordEvent(
                username,
                EventType.LOGIN_SUCCESS,
                request != null ? request.getRemoteAddr() : "unknown",
                request != null ? request.getHeader("User-Agent") : "unknown",
                true,
                null
        );
    }

    @EventListener
    public void onFailure(AbstractAuthenticationFailureEvent event) {
        String username = event.getAuthentication().getName();
        HttpServletRequest request = getCurrentRequest();

        SecurityEvent savedEvent = securityEventService.recordEvent(
                username,
                EventType.LOGIN_FAILED,
                request != null ? request.getRemoteAddr() : "unknown",
                request != null ? request.getHeader("User-Agent") : "unknown",
                false,
                event.getException().getMessage()
        );

        ruleEngineService.evaluateLoginFailure(savedEvent);
    }

    private HttpServletRequest getCurrentRequest() {
        ServletRequestAttributes attrs =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        return attrs != null ? attrs.getRequest() : null;
    }
}