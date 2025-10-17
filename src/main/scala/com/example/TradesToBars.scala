package com.example

import java.time.ZonedDateTime

import scala.concurrent.duration.Duration

import cats.data.NonEmptyList
import cats.implicits.toReducibleOps

object TradesToBars extends App {
  def tradesToBars(trades: List[Trade], interval: Duration): List[Bar] =
    trades
      .sortBy(_.timestamp)
      .groupBy(trade => getBarStartTime(trade.timestamp, interval.toMinutes.toInt))
      .toList
      .map { case (barStart, bucketTrades) => createBar(barStart, bucketTrades) }
      .sortBy(_.time)

  private def getBarStartTime(timestamp: ZonedDateTime, intervalMinutes: Int): ZonedDateTime = {
    val minutes = timestamp.getMinute
    val barStartMinute = minutes - (minutes % intervalMinutes)
    timestamp
      .withSecond(0)
      .withNano(0)
      .withMinute(barStartMinute)
  }

  private def createBar(barStart: ZonedDateTime, trades: List[Trade]): Bar =
    NonEmptyList
      .fromList(trades.map(_.price))
      .fold(Bar.emptyBar(barStart))(prices =>
        Bar(
          time = barStart,
          open = prices.head,
          high = prices.maximum,
          low = prices.minimum,
          close = prices.last,
        )
      )
}
