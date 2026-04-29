package com.why.work.dto;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

public class ScheduleUpdateRequest {

    @NotNull(message = "号源总数不能为空")
    @Min(value = 1, message = "号源总数至少为 1")
    private Integer totalCount;

    @NotNull(message = "号源状态不能为空")
    private String slotStatus;

    public Integer getTotalCount() {
        return totalCount;
    }

    public void setTotalCount(Integer totalCount) {
        this.totalCount = totalCount;
    }

    public String getSlotStatus() {
        return slotStatus;
    }

    public void setSlotStatus(String slotStatus) {
        this.slotStatus = slotStatus;
    }
}
