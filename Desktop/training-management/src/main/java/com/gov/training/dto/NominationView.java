package com.gov.training.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NominationView {
    private Long nominationId;
    private String employeeNo;
    private String officerName;
    private String nominatingDepartment;
    private String status;
    /** 1-based position in the FIFO waiting list; null when not applicable (e.g. CONFIRMED). */
    private Integer waitlistPosition;
}
