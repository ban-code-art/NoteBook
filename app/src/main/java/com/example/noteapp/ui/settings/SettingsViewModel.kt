package com.example.noteapp.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.noteapp.data.repository.NoteRepository
import com.example.noteapp.data.repository.TodoRepository
import com.example.noteapp.util.DateUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val noteRepo: NoteRepository,
    private val todoRepo: TodoRepository
) : ViewModel() {

    data class Stats(
        val noteCount: Int = 0,
        val completionRate: Int = 0,  // 0-100
        val consecutiveDays: Int = 0
    )

    private val _stats = MutableStateFlow(Stats())
    val stats: StateFlow<Stats> = _stats.asStateFlow()

    init {
        // 笔记数量和完成率用 Flow 实时监听
        viewModelScope.launch {
            combine(
                noteRepo.getActiveNoteCount(),
                todoRepo.getActiveTodoCount(),
                todoRepo.getCompletedTodoCount()
            ) { noteCount, activeCount, completedCount ->
                val totalTodos = activeCount + completedCount
                val rate = if (totalTodos > 0) (completedCount * 100 / totalTodos) else 0
                Stats(noteCount = noteCount, completionRate = rate, consecutiveDays = _stats.value.consecutiveDays)
            }.collect { _stats.value = it }
        }

        // 连续天数独立计算（需要查询原始时间戳）
        viewModelScope.launch {
            val noteDates = noteRepo.getAllActivityDates()
            val todoDates = todoRepo.getAllActivityDates()
            val allDates = (noteDates + todoDates)
                .map { DateUtils.startOfDay(it) }
                .distinct()
                .sortedDescending()

            val days = computeConsecutiveDays(allDates)
            _stats.value = _stats.value.copy(consecutiveDays = days)
        }
    }

    /**
     * 计算从今天往回数的连续活跃天数
     */
    private fun computeConsecutiveDays(sortedDates: List<Long>): Int {
        if (sortedDates.isEmpty()) return 0

        val today = DateUtils.startOfDay(System.currentTimeMillis())
        var count = 0
        var expected = today

        for (date in sortedDates) {
            if (date == expected) {
                count++
                expected -= 24 * 60 * 60 * 1000L
            } else if (date < expected) {
                break // 中间断了
            }
            // date > expected 说明有未来的日期，跳过
        }
        return count
    }

    class Factory(
        private val noteRepo: NoteRepository,
        private val todoRepo: TodoRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SettingsViewModel(noteRepo, todoRepo) as T
        }
    }
}
