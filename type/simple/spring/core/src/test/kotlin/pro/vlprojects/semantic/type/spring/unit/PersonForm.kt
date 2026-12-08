package pro.vlprojects.semantic.type.spring.unit

import org.springframework.format.annotation.DateTimeFormat

class PersonForm(@field:DateTimeFormat(pattern = "dd.MM.yyyy") val birthday: Birthday)
