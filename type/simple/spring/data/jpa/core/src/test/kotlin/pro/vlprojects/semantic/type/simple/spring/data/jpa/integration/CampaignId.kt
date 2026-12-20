package pro.vlprojects.semantic.type.simple.spring.data.jpa.integration

import pro.vlprojects.semantic.type.simple.factory.TypedUuidFactory
import java.util.UUID

class CampaignId private constructor(value: UUID) : Identifier<UUID>(value) {

    companion object Factory : TypedUuidFactory<CampaignId>(::CampaignId)
}
