package com.gov.training.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NominationImportResult {
    private List<NominationView> confirmed = new ArrayList<>();
    private List<NominationView> waitlisted = new ArrayList<>();
    private List<DuplicateView> duplicatesBlocked = new ArrayList<>();
}
