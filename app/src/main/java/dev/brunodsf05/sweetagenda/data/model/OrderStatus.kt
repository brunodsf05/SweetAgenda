package dev.brunodsf05.sweetagenda.data.model

enum class OrderStatus {
    NOT_STARTED, IN_PROGRESS, FINISHED, DELIVERED, CANCELED;

    /**
     * Work means preparing and delivering the order.
     */
    fun needsWork(): Boolean {
        return this == NOT_STARTED || this == IN_PROGRESS || this == FINISHED
    }
}