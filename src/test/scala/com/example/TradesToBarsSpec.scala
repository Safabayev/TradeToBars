package com.example

import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers

import java.time.{ZoneId, ZonedDateTime}
import scala.concurrent.duration._

class TradesToBarsSpec extends AnyFlatSpec with Matchers {

  val utc: ZoneId = ZoneId.of("UTC")

  def createTrade(year: Int, month: Int, day: Int, hour: Int, minute: Int, second: Int, price: Double): Trade = {
    Trade(
      timestamp = ZonedDateTime.of(year, month, day, hour, minute, second, 0, utc),
      price = price
    )
  }

  "tradesToBars" should "handle empty list of trades" in {
    val result = TradesToBars.tradesToBars(List.empty, 5.minutes)
    result shouldBe empty
  }

  it should "create a single bar from trades within one interval" in {
    val trades = List(
      createTrade(2025, 1, 15, 10, 0, 10, 100.0),
      createTrade(2025, 1, 15, 10, 1, 20, 102.0),
      createTrade(2025, 1, 15, 10, 2, 30, 98.0),
      createTrade(2025, 1, 15, 10, 3, 40, 101.0)
    )

    val result = TradesToBars.tradesToBars(trades, 5.minutes)

    result should have length 1
    val bar = result.head
    bar.time shouldBe ZonedDateTime.of(2025, 1, 15, 10, 0, 0, 0, utc)
    bar.open shouldBe 100.0
    bar.high shouldBe 102.0
    bar.low shouldBe 98.0
    bar.close shouldBe 101.0
  }

  it should "create multiple bars from trades spanning multiple intervals" in {
    val trades = List(
      createTrade(2025, 1, 15, 10, 0, 10, 100.0),
      createTrade(2025, 1, 15, 10, 2, 20, 105.0),
      createTrade(2025, 1, 15, 10, 5, 30, 110.0),
      createTrade(2025, 1, 15, 10, 7, 40, 108.0),
      createTrade(2025, 1, 15, 10, 10, 50, 115.0)
    )

    val result = TradesToBars.tradesToBars(trades, 5.minutes)

    result should have length 3

    // First bar (10:00-10:05)
    result.head.time shouldBe ZonedDateTime.of(2025, 1, 15, 10, 0, 0, 0, utc)
    result.head.open shouldBe 100.0
    result.head.high shouldBe 105.0
    result.head.low shouldBe 100.0
    result.head.close shouldBe 105.0

    // Second bar (10:05-10:10)
    result(1).time shouldBe ZonedDateTime.of(2025, 1, 15, 10, 5, 0, 0, utc)
    result(1).open shouldBe 110.0
    result(1).high shouldBe 110.0
    result(1).low shouldBe 108.0
    result(1).close shouldBe 108.0

    // Third bar (10:10-10:15)
    result(2).time shouldBe ZonedDateTime.of(2025, 1, 15, 10, 10, 0, 0, utc)
    result(2).open shouldBe 115.0
    result(2).high shouldBe 115.0
    result(2).low shouldBe 115.0
    result(2).close shouldBe 115.0
  }

  it should "handle trades in unsorted order" in {
    val trades = List(
      createTrade(2025, 1, 15, 10, 3, 40, 101.0),
      createTrade(2025, 1, 15, 10, 0, 10, 100.0),
      createTrade(2025, 1, 15, 10, 2, 30, 98.0),
      createTrade(2025, 1, 15, 10, 1, 20, 102.0)
    )

    val result = TradesToBars.tradesToBars(trades, 5.minutes)

    result should have length 1
    val bar = result.head
    bar.open shouldBe 100.0 // First trade by time
    bar.high shouldBe 102.0
    bar.low shouldBe 98.0
    bar.close shouldBe 101.0 // Last trade by time
  }

  it should "correctly align bars to interval boundaries" in {
    val trades = List(
      createTrade(2025, 1, 15, 10, 7, 10, 100.0), // Should be in 10:05 bar
      createTrade(2025, 1, 15, 10, 13, 20, 105.0), // Should be in 10:10 bar
      createTrade(2025, 1, 15, 10, 23, 30, 110.0) // Should be in 10:20 bar
    )

    val result = TradesToBars.tradesToBars(trades, 5.minutes)

    result should have length 3
    result.head.time shouldBe ZonedDateTime.of(2025, 1, 15, 10, 5, 0, 0, utc)
    result(1).time shouldBe ZonedDateTime.of(2025, 1, 15, 10, 10, 0, 0, utc)
    result(2).time shouldBe ZonedDateTime.of(2025, 1, 15, 10, 20, 0, 0, utc)
  }

  it should "work with 1-minute intervals" in {
    val trades = List(
      createTrade(2025, 1, 15, 10, 0, 10, 100.0),
      createTrade(2025, 1, 15, 10, 0, 30, 102.0),
      createTrade(2025, 1, 15, 10, 1, 10, 105.0),
      createTrade(2025, 1, 15, 10, 1, 40, 103.0)
    )

    val result = TradesToBars.tradesToBars(trades, 1.minute)

    result should have length 2

    // First minute
    result.head.time shouldBe ZonedDateTime.of(2025, 1, 15, 10, 0, 0, 0, utc)
    result.head.open shouldBe 100.0
    result.head.close shouldBe 102.0

    // Second minute
    result(1).time shouldBe ZonedDateTime.of(2025, 1, 15, 10, 1, 0, 0, utc)
    result(1).open shouldBe 105.0
    result(1).close shouldBe 103.0
  }

  it should "work with 15-minute intervals" in {
    val trades = List(
      createTrade(2025, 1, 15, 10, 0, 10, 100.0),
      createTrade(2025, 1, 15, 10, 7, 20, 105.0),
      createTrade(2025, 1, 15, 10, 14, 30, 98.0),
      createTrade(2025, 1, 15, 10, 15, 40, 110.0),
      createTrade(2025, 1, 15, 10, 25, 50, 115.0)
    )

    val result = TradesToBars.tradesToBars(trades, 15.minutes)

    result should have length 2

    // 10:00-10:15 bar
    result.head.time shouldBe ZonedDateTime.of(2025, 1, 15, 10, 0, 0, 0, utc)
    result.head.open shouldBe 100.0
    result.head.high shouldBe 105.0
    result.head.low shouldBe 98.0
    result.head.close shouldBe 98.0

    // 10:15-10:30 bar
    result(1).time shouldBe ZonedDateTime.of(2025, 1, 15, 10, 15, 0, 0, utc)
    result(1).open shouldBe 110.0
    result(1).close shouldBe 115.0
  }

  it should "handle a single trade" in {
    val trades = List(
      createTrade(2025, 1, 15, 10, 5, 30, 100.0)
    )

    val result = TradesToBars.tradesToBars(trades, 5.minutes)

    result should have length 1
    val bar = result.head
    bar.time shouldBe ZonedDateTime.of(2025, 1, 15, 10, 5, 0, 0, utc)
    bar.open shouldBe 100.0
    bar.high shouldBe 100.0
    bar.low shouldBe 100.0
    bar.close shouldBe 100.0
  }

  it should "handle trades with same timestamp" in {
    val trades = List(
      createTrade(2025, 1, 15, 10, 0, 10, 100.0),
      createTrade(2025, 1, 15, 10, 0, 10, 102.0),
      createTrade(2025, 1, 15, 10, 0, 10, 98.0)
    )

    val result = TradesToBars.tradesToBars(trades, 5.minutes)

    result should have length 1
    val bar = result.head
    bar.time shouldBe ZonedDateTime.of(2025, 1, 15, 10, 0, 0, 0, utc)
    bar.high shouldBe 102.0
    bar.low shouldBe 98.0
  }

  it should "strip seconds and nanoseconds from bar timestamps" in {
    val trades = List(
      createTrade(2025, 1, 15, 10, 2, 45, 100.0)
    )

    val result = TradesToBars.tradesToBars(trades, 5.minutes)

    result should have length 1
    val bar = result.head
    bar.time.getSecond shouldBe 0
    bar.time.getNano shouldBe 0
  }

  it should "handle hour boundary transitions" in {
    val trades = List(
      createTrade(2025, 1, 15, 9, 58, 10, 100.0),
      createTrade(2025, 1, 15, 9, 59, 30, 102.0),
      createTrade(2025, 1, 15, 10, 0, 10, 105.0),
      createTrade(2025, 1, 15, 10, 2, 20, 103.0)
    )

    val result = TradesToBars.tradesToBars(trades, 5.minutes)

    result should have length 2

    // 9:55-10:00 bar
    result.head.time shouldBe ZonedDateTime.of(2025, 1, 15, 9, 55, 0, 0, utc)
    result.head.open shouldBe 100.0
    result.head.close shouldBe 102.0

    // 10:00-10:05 bar
    result(1).time shouldBe ZonedDateTime.of(2025, 1, 15, 10, 0, 0, 0, utc)
    result(1).open shouldBe 105.0
    result(1).close shouldBe 103.0
  }

  it should "handle day boundary transitions" in {
    val trades = List(
      createTrade(2025, 1, 15, 23, 58, 10, 100.0),
      createTrade(2025, 1, 16, 0, 2, 20, 105.0)
    )

    val result = TradesToBars.tradesToBars(trades, 5.minutes)

    result should have length 2
    result.head.time shouldBe ZonedDateTime.of(2025, 1, 15, 23, 55, 0, 0, utc)
    result(1).time shouldBe ZonedDateTime.of(2025, 1, 16, 0, 0, 0, 0, utc)
  }

  it should "produce bars in chronological order even with unsorted input" in {
    val trades = List(
      createTrade(2025, 1, 15, 10, 20, 10, 100.0),
      createTrade(2025, 1, 15, 10, 5, 20, 102.0),
      createTrade(2025, 1, 15, 10, 15, 30, 105.0),
      createTrade(2025, 1, 15, 10, 10, 40, 103.0)
    )

    val result = TradesToBars.tradesToBars(trades, 5.minutes)

    result should have length 4
    result.head.time shouldBe ZonedDateTime.of(2025, 1, 15, 10, 5, 0, 0, utc)
    result(1).time shouldBe ZonedDateTime.of(2025, 1, 15, 10, 10, 0, 0, utc)
    result(2).time shouldBe ZonedDateTime.of(2025, 1, 15, 10, 15, 0, 0, utc)
    result(3).time shouldBe ZonedDateTime.of(2025, 1, 15, 10, 20, 0, 0, utc)
  }

  it should "handle trades with decimal prices correctly" in {
    val trades = List(
      createTrade(2025, 1, 15, 10, 0, 10, 100.50),
      createTrade(2025, 1, 15, 10, 1, 20, 100.75),
      createTrade(2025, 1, 15, 10, 2, 30, 100.25)
    )

    val result = TradesToBars.tradesToBars(trades, 5.minutes)

    result should have length 1
    val bar = result.head
    bar.open shouldBe 100.50
    bar.high shouldBe 100.75
    bar.low shouldBe 100.25
    bar.close shouldBe 100.25
  }

  it should "handle negative prices" in {
    val trades = List(
      createTrade(2025, 1, 15, 10, 0, 10, -5.0),
      createTrade(2025, 1, 15, 10, 1, 20, -2.0),
      createTrade(2025, 1, 15, 10, 2, 30, -10.0)
    )

    val result = TradesToBars.tradesToBars(trades, 5.minutes)

    result should have length 1
    val bar = result.head
    bar.open shouldBe -5.0
    bar.high shouldBe -2.0
    bar.low shouldBe -10.0
    bar.close shouldBe -10.0
  }

  it should "handle very large price values" in {
    val trades = List(
      createTrade(2025, 1, 15, 10, 0, 10, 1000000.0),
      createTrade(2025, 1, 15, 10, 1, 20, 2000000.0)
    )

    val result = TradesToBars.tradesToBars(trades, 5.minutes)

    result should have length 1
    val bar = result.head
    bar.open shouldBe 1000000.0
    bar.high shouldBe 2000000.0
    bar.close shouldBe 2000000.0
  }
}