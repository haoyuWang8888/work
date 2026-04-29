package com.why.work.dto;

import javax.validation.constraints.NotNull;

public class AppointmentCreateRequest {

    @NotNull(message = "就诊人不能为空")
    private Long patientProfileId;

    @NotNull(message = "排班不能为空")
    private Long scheduleSlotId;

    public Long getPatientProfileId() {
        return patientProfileId;
    }

    public void setPatientProfileId(Long patientProfileId) {
        this.patientProfileId = patientProfileId;
    }

    public Long getScheduleSlotId() {
        return scheduleSlotId;
    }

    public void setScheduleSlotId(Long scheduleSlotId) {
        this.scheduleSlotId = scheduleSlotId;
    }
}
