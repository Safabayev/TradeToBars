# TradeToBars

A Scala application that converts trade data into OHLC (Open, High, Low, Close) bars/candles with configurable time
intervals.

## Requirements

- Java 17
- SBT
- Scala 2.13.16

## Dependencies

- cats-core 2.13.0
- cats-effect 3.6.3
- scalatest 3.2.19 (for testing)

## Usage

The application provides functionality to convert a list of trades into time-based OHLC bars:

## Testing

To run the tests, execute:
``sbt test``