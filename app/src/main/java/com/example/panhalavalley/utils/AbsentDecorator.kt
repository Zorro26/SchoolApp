package com.example.panhalavalley.utils

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import com.prolificinteractive.materialcalendarview.CalendarDay
import com.prolificinteractive.materialcalendarview.DayViewDecorator
import com.prolificinteractive.materialcalendarview.DayViewFacade

/**
 * Decorator to highlight absent dates in RED on the MaterialCalendarView.
 */
class AbsentDecorator(private val dates: Set<CalendarDay>) : DayViewDecorator {

    override fun shouldDecorate(day: CalendarDay): Boolean {
        return dates.contains(day)
    }

    override fun decorate(view: DayViewFacade) {
        // Highlighting with a red circle/background
        view.setBackgroundDrawable(ColorDrawable(Color.parseColor("#E63946")))
    }
}
