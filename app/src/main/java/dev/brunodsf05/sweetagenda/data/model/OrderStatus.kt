package dev.brunodsf05.sweetagenda.data.model

enum class OrderStatus {
    NOT_STARTED, IN_PROGRESS, FINISHED, DELIVERED, CANCELED;

    fun needsWork(): Boolean {
        return this == NOT_STARTED || this == IN_PROGRESS
    }
}