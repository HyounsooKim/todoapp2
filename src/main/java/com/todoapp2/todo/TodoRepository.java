package com.todoapp2.todo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface TodoRepository extends JpaRepository<TodoItem, Long> {

    List<TodoItem> findByDateOrderByIdAsc(LocalDate date);

    @Query("""
            select t.date as date,
                   count(t) as totalCount,
                   sum(case when t.done = false then 1 else 0 end) as incompleteCount
            from TodoItem t
            where t.date between :start and :end
            group by t.date
            """)
    List<TodoDaySummary> summarizeByDateBetween(@Param("start") LocalDate start, @Param("end") LocalDate end);
}
