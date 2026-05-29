package com.kms.pincock.core.model

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime

private val WEEKDAY_KO = listOf("월", "화", "수", "목", "금", "토", "일")

fun LocalDate.koLabel(): String = "$monthNumber/$dayOfMonth (${WEEKDAY_KO[dayOfWeek.ordinal]})"
fun LocalTime.hhmm(): String = "%02d:%02d".format(hour, minute)
fun Session.dateLabelKo(): String = startTime?.let { "${date.koLabel()} ${it.hhmm()}" } ?: date.koLabel()
