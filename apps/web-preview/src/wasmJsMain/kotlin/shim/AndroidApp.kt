package android.app
import android.content.Context
import preview.Demo
class PickerView { var minDate: Long = 0 }
class DatePickerDialog(c: Context, val on: (PickerView, Int, Int, Int) -> Unit, val y: Int, val m: Int, val d: Int) { val datePicker = PickerView(); fun show() { Demo.picker = this } }
class TimePickerDialog(c: Context, val on: (PickerView, Int, Int) -> Unit, val h: Int, val m: Int, val is24: Boolean) { fun show() { Demo.picker = this } }
