package com.jetbrains.ui.changelists.data

enum class IdeTestTarget {
  IC,
  PY,
  ;

  companion object {
    fun activeForTests(): List<IdeTestTarget> {
      val v = (System.getProperty("changelists.ide") ?: "").trim().uppercase()
      return when (v) {
        "IC", "IDEA", "COMMUNITY" -> listOf(IC)
        "PY", "PYCHARM" -> listOf(PY)
        else -> entries.toList()
      }
    }
  }
}
