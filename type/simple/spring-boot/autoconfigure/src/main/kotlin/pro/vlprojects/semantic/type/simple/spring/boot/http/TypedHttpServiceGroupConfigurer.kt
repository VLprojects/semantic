package pro.vlprojects.semantic.type.simple.spring.boot.http

import org.springframework.format.support.DefaultFormattingConversionService
import org.springframework.web.client.RestClient
import org.springframework.web.client.support.RestClientHttpServiceGroupConfigurer
import org.springframework.web.service.registry.HttpServiceGroupConfigurer
import pro.vlprojects.semantic.type.simple.spring.TypedUnboxingConverter

// The service of a proxy factory is DefaultFormattingConversionService by default: the same one, plus the converter.
public class TypedHttpServiceGroupConfigurer : RestClientHttpServiceGroupConfigurer {

    override fun configureGroups(groups: HttpServiceGroupConfigurer.Groups<RestClient.Builder>) {
        val conversionService = createConversionService()

        groups.forEachProxyFactory { _, factoryBuilder -> factoryBuilder.conversionService(conversionService) }
    }

    private fun createConversionService(): DefaultFormattingConversionService {
        val conversionService = DefaultFormattingConversionService()

        conversionService.addConverter(TypedUnboxingConverter { conversionService })

        return conversionService
    }
}
