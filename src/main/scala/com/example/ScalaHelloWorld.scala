package com.example

import org.apache.commons.lang3.StringUtils

object ScalaHelloWorld {
  def main(args: Array[String]): Unit = {
    val greeting = "hello from scala"
    println(StringUtils.capitalize(greeting) + "!")
  }
}
