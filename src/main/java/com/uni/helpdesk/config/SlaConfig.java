package com.uni.helpdesk.config;

import com.uni.helpdesk.domain.SlaPolicy;
import com.uni.helpdesk.domain.WorkingHoursCalendar;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Provides the SLA rules, which are plain domain classes without Spring annotations.
 */
@Configuration
public class SlaConfig {

    @Bean
    public WorkingHoursCalendar workingHoursCalendar() {
        return new WorkingHoursCalendar();
    }

    @Bean
    public SlaPolicy slaPolicy(WorkingHoursCalendar calendar) {
        return new SlaPolicy(calendar);
    }
}
