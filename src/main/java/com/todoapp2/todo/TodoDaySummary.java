package com.todoapp2.todo;

import java.time.LocalDate;

public interface TodoDaySummary {
    LocalDate getDate();

    long getTotalCount();

    long getIncompleteCount();
}
