package com.todoapp2.todo;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class TodoService {

    private final TodoRepository todoRepository;

    public TodoService(TodoRepository todoRepository) {
        this.todoRepository = todoRepository;
    }

    @Transactional(readOnly = true)
    public List<TodoItem> getTodos(LocalDate date) {
        return todoRepository.findByDateOrderByIdAsc(date);
    }

    @Transactional
    public TodoItem saveOrUpdate(Long id, LocalDate date, String title, String details, boolean done) {
        TodoItem item;
        if (id == null) {
            item = new TodoItem(date, title, details, done);
        } else {
            item = todoRepository.findById(id).orElseGet(() -> new TodoItem(date, title, details, done));
            item.setDate(date);
            item.setTitle(title);
            item.setDetails(details);
            item.setDone(done);
        }
        return todoRepository.save(item);
    }

    @Transactional
    public void delete(long id) {
        todoRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public Map<LocalDate, DayMarker> getMonthMarkers(YearMonth month) {
        LocalDate start = month.atDay(1);
        LocalDate end = month.atEndOfMonth();

        List<TodoDaySummary> summaries = todoRepository.summarizeByDateBetween(start, end);
        Map<LocalDate, DayMarker> result = new HashMap<>();
        for (TodoDaySummary s : summaries) {
            if (s.getTotalCount() <= 0) {
                continue;
            }
            DayMarker marker = (s.getIncompleteCount() > 0) ? DayMarker.INCOMPLETE : DayMarker.ALL_DONE;
            result.put(s.getDate(), marker);
        }
        return result;
    }
}
