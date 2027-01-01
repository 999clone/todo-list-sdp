package org.example.service.sorting;

import org.example.model.value.OverdueTaskItem;

import java.util.List;

/**
 * Strategy abstraction for ordering overdue tasks (OCP &amp; LSP).
 * New ordering criteria can be introduced without modifying {@code TaskService}.
 */
public interface TaskSortStrategy {

    /**
     * Returns a new immutable list sorted according to this strategy without mutating the input list.
     *
     * @param items non-null list of overdue task projections
     * @return sorted immutable list containing the exact same elements
     */
    List<OverdueTaskItem> sort(List<OverdueTaskItem> items);
}
