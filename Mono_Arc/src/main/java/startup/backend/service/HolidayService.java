package startup.backend.service;

import startup.backend.dto.HolidayBulkResponse;
import startup.backend.dto.HolidayDto;
import java.util.List;
import java.util.Map;

public interface HolidayService {
    List<HolidayDto> getAllHolidays();
    //HolidayDto addHoliday(HolidayDto dto);
    HolidayBulkResponse addMultipleHolidays(List<HolidayDto> dtos);

}
