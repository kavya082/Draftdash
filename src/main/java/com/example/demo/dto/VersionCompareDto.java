package com.example.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VersionCompareDto {
    private VersionResponseDto versionA;
    private VersionResponseDto versionB;
    private int wordCountA;
    private int wordCountB;
    private int wordCountDelta;
    private double changePercentage;
}
