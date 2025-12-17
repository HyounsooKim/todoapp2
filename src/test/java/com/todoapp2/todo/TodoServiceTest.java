package com.todoapp2.todo;

import com.todoapp2.TodoApp2Spring;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(classes = TodoApp2Spring.class)
@ActiveProfiles("test")
class TodoServiceTest {

    @Autowired
    TodoService todoService;

    @Test
    void monthMarkers_areIncompleteWhenAnyNotDone() {
        LocalDate d = LocalDate.of(2025, 12, 17);
        todoService.saveOrUpdate(null, d, "t1", "", false);
        todoService.saveOrUpdate(null, d, "t2", "", true);

        Map<LocalDate, DayMarker> markers = todoService.getMonthMarkers(YearMonth.from(d));
        assertThat(markers.get(d)).isEqualTo(DayMarker.INCOMPLETE);
    }

    @Test
    void monthMarkers_areAllDoneWhenAllDone() {
        LocalDate d = LocalDate.of(2025, 12, 18);
        todoService.saveOrUpdate(null, d, "t1", "", true);

        Map<LocalDate, DayMarker> markers = todoService.getMonthMarkers(YearMonth.from(d));
        assertThat(markers.get(d)).isEqualTo(DayMarker.ALL_DONE);
    }
}
