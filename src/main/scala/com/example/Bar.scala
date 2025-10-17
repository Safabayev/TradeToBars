package com.example

import java.time.ZonedDateTime

case class Bar(
    time: ZonedDateTime,
    open: Double,
    high: Double,
    low: Double,
    close: Double,
  )

object Bar {
  def emptyBar(time: ZonedDateTime): Bar =
    Bar(time, Double.NaN, Double.NaN, Double.NaN, Double.NaN)
}
