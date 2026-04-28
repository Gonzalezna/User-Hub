package com.dev.userhub.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AdminStatsDto {

    private long totalUsers;
    private long usersThisMonth;
}
