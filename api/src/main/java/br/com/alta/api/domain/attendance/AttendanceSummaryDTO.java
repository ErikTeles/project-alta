package br.com.alta.api.domain.attendance;

import java.util.List;
import java.util.UUID;

public record AttendanceSummaryDTO(
        Integer rate,
        long present,
        long absent,
        long total,
        Integer previousRate,
        List<DepartmentAttendanceDTO> byDepartment
) {
    public record DepartmentAttendanceDTO(
            UUID departmentId,
            String departmentName,
            Integer rate,
            long present,
            long absent,
            long total
    ) {
    }
}
