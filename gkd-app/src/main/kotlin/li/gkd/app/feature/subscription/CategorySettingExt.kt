package li.gkd.app.feature.subscription

import li.gkd.app.domain.rule.CategorySetting
import li.gkd.app.ui.component.GkIconSource
import li.gkd.app.ui.component.GkIcons

val CategorySetting.icon: GkIconSource
    get() = when (this) {
        CategorySetting.FollowSubscription -> GkIcons.StackedDocuments
        CategorySetting.Enabled -> GkIcons.CheckCircle
        CategorySetting.Disabled -> GkIcons.RemoveCircleOutline
        CategorySetting.GroupDefault -> GkIcons.FlashOn
    }
