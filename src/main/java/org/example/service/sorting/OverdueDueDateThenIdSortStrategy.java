package org.example.service.sorting;

import org.example.model.value.OverdueTaskItem;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/**
 * Default US 12 ordering: oldest due date first, then ascending task id for equal due dates.
 */
public class OverdueDueDateThenIdSortStrategy implements TaskSortStrategy {
    private static final Comparator<OverdueTaskItem> ORDER =
            Comparator.comparing(OverdueTaskItem::getDueDate)
                    .thenComparingLong(OverdueTaskItem::getTaskId);

    @Override
    public List<OverdueTaskItem> sort(List<OverdueTaskItem> items) {
        Objects.requireNonNull(items, "items must not be null");
        return items.stream().sorted(ORDER).toList();
    }
}
