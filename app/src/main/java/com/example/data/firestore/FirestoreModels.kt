package com.example.data.firestore

import androidx.annotation.Keep
import com.example.data.DashboardWidget
import com.example.data.WidgetCategory
import com.example.data.WidgetType
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.PropertyName
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class FirestoreWidgetConfig(
    @DocumentId val id: String = "",
    val widgetId: String = "",
    val title: String = "",
    val subtitle: String = "",
    val category: String = "",
    val widgetType: String = "",
    @get:PropertyName("isEnabled")
    @field:PropertyName("isEnabled")
    val isEnabled: Boolean = true,
    val order: Int = 0,
    val userId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toDomainWidget(): DashboardWidget {
        val cat = WidgetCategory.entries.firstOrNull { it.name == category }
            ?: WidgetCategory.SUMMARY_CARDS
        val type = WidgetType.entries.firstOrNull { it.name == widgetType }
            ?: WidgetType.EXECUTIVE_METRICS

        return DashboardWidget(
            id = widgetId.ifBlank { id },
            title = title,
            subtitle = subtitle,
            category = cat,
            widgetType = type,
            isEnabled = isEnabled,
            order = order
        )
    }

    companion object {
        fun fromSnapshot(doc: DocumentSnapshot): FirestoreWidgetConfig {
            val behavior = DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            return FirestoreWidgetConfig(
                id = doc.id,
                widgetId = doc.getString("widgetId") ?: doc.id,
                title = doc.getString("title").orEmpty(),
                subtitle = doc.getString("subtitle").orEmpty(),
                category = doc.getString("category").orEmpty(),
                widgetType = doc.getString("widgetType").orEmpty(),
                isEnabled = doc.getBoolean("isEnabled") ?: true,
                order = (doc.getLong("order") ?: 0L).toInt(),
                userId = doc.getString("userId").orEmpty(),
                createdAt = doc.getTimestamp("createdAt", behavior),
                updatedAt = doc.getTimestamp("updatedAt", behavior)
            )
        }

        fun fromDomainWidget(widget: DashboardWidget, userId: String): FirestoreWidgetConfig {
            return FirestoreWidgetConfig(
                id = widget.id,
                widgetId = widget.id,
                title = widget.title,
                subtitle = widget.subtitle,
                category = widget.category.name,
                widgetType = widget.widgetType.name,
                isEnabled = widget.isEnabled,
                order = widget.order,
                userId = userId
            )
        }
    }
}
