package com.gov.training.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CancellationResult {
    private Long cancelledNominationId;
    /** The waitlisted officer who was auto-promoted to CONFIRMED, or null if nobody was waiting. */
    private NominationView promoted;
    private String message;
}
