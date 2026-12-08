package com.startahb.crm.tracking.entity.timesheet;

import com.fasterxml.jackson.annotation.JsonFormat;

@JsonFormat(shape = JsonFormat.Shape.STRING)  // to allow lower case from UI
public enum Job {
    DEVELOPMENT,
    TESTING,
    SUPPORT,
}