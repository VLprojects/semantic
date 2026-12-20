package pro.vlprojects.semantic.type.simple.spring.data.jpa.integration

import jakarta.persistence.EmbeddedId
import jakarta.persistence.Entity

@Entity
class Newsletter(
    @EmbeddedId
    val id: PurchaseId,
    val campaignId: CampaignId,
    val schedule: Schedule,
    sender: Phone,
) : AbstractMailing(sender)
